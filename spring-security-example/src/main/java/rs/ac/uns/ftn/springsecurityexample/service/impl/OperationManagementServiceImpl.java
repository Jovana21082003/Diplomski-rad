package rs.ac.uns.ftn.springsecurityexample.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.springsecurityexample.dto.CancelOperationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateOperationReportRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateOperationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.OperationAdvancePaymentRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.OperationResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.PatientResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.ReportResponse;
import rs.ac.uns.ftn.springsecurityexample.model.AdministrativeWorker;
import rs.ac.uns.ftn.springsecurityexample.model.Doctor;
import rs.ac.uns.ftn.springsecurityexample.model.Examination;
import rs.ac.uns.ftn.springsecurityexample.model.ExaminationKind;
import rs.ac.uns.ftn.springsecurityexample.model.ExaminationStatus;
import rs.ac.uns.ftn.springsecurityexample.model.MedicalTechnician;
import rs.ac.uns.ftn.springsecurityexample.model.Operation;
import rs.ac.uns.ftn.springsecurityexample.model.OperationStatus;
import rs.ac.uns.ftn.springsecurityexample.model.Patient;
import rs.ac.uns.ftn.springsecurityexample.model.PreoperativeExamination;
import rs.ac.uns.ftn.springsecurityexample.model.Report;
import rs.ac.uns.ftn.springsecurityexample.model.Room;
import rs.ac.uns.ftn.springsecurityexample.model.RoomType;
import rs.ac.uns.ftn.springsecurityexample.model.User;
import rs.ac.uns.ftn.springsecurityexample.repository.AdministrativeWorkerRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.DoctorRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.ExaminationRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.MedicalTechnicianRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.OperationRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.PatientRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.ReportRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.RoomRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.UserRepository;
import rs.ac.uns.ftn.springsecurityexample.service.OperationManagementService;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly = true)
public class OperationManagementServiceImpl implements OperationManagementService {

    @Autowired
    private OperationRepository operationRepository;

    @Autowired
    private AdministrativeWorkerRepository administrativeWorkerRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private ExaminationRepository examinationRepository;

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private MedicalTechnicianRepository medicalTechnicianRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional
    public OperationResponse create(CreateOperationRequest request) {
        AdministrativeWorker scheduledBy = administrativeWorkerRepository.findById(request.getScheduledById())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Administrativni radnik nije pronađen."));

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Pacijent nije pronađen."));

        Room room = resolveOperationRoom(request.getRoomId());
        List<Doctor> doctors = resolveDoctors(request.getDoctorIds());
        List<MedicalTechnician> nurses = resolveNurses(request.getNurseIds());
        validateOperationTeam(doctors, nurses);

        LocalDateTime plannedEndAt = request.getScheduledAt().plusMinutes(request.getDurationMinutes());
        validateAvailability(doctors, nurses, patient, room, request.getScheduledAt(), plannedEndAt, null);

        Operation operation = new Operation();
        operation.setScheduledBy(scheduledBy);
        operation.setPatient(patient);
        operation.setRoom(room);
        operation.setDoctors(doctors);
        operation.setNurses(nurses);
        operation.setScheduledAt(request.getScheduledAt());
        operation.setDurationMinutes(request.getDurationMinutes());
        operation.setPlannedEndAt(plannedEndAt);
        operation.setAdvanceAmount(request.getAdvanceAmount());
        operation.setAdvancePaid(false);
        operation.setStatus(OperationStatus.PENDING_CONFIRMATION);

        return mapToResponse(operationRepository.save(operation));
    }

    @Override
    @Transactional
    public OperationResponse confirmAdvancePayment(Long operationId, OperationAdvancePaymentRequest request) {
        Operation operation = findOperationEntity(operationId);
        if (operation.getStatus() == OperationStatus.CANCELLED) {
            throw new ResponseStatusException(BAD_REQUEST, "Otkazana operacija ne može menjati status avansa.");
        }

        operation.setAdvancePaid(Boolean.TRUE.equals(request.getPaid()));
        operation.setAdvancePaidAt(Boolean.TRUE.equals(request.getPaid())
                ? (request.getPaidAt() != null ? request.getPaidAt() : LocalDateTime.now())
                : null);

        return mapToResponse(operationRepository.save(operation));
    }

    @Override
    @Transactional
    public OperationResponse confirmOperation(Long operationId) {
        Operation operation = findOperationEntity(operationId);
        if (operation.getStatus() == OperationStatus.CANCELLED) {
            throw new ResponseStatusException(BAD_REQUEST, "Otkazana operacija ne može biti potvrđena.");
        }
        if (operation.getStatus() == OperationStatus.CONFIRMED) {
            throw new ResponseStatusException(BAD_REQUEST, "Operacija je već potvrđena.");
        }
        if (!operation.isAdvancePaid()) {
            throw new ResponseStatusException(BAD_REQUEST, "Operacija ne može biti potvrđena dok avans nije evidentiran kao plaćen.");
        }
        PreoperativeStatusSnapshot preoperativeStatus = resolvePreoperativeStatus(operation);
        if (!preoperativeStatus.approved()) {
            throw new ResponseStatusException(BAD_REQUEST, "Operacija ne može biti potvrđena dok preoperativni pregled nije odobren u izveštaju.");
        }

        operation.setPreoperativeExamination(preoperativeStatus.examination());
        operation.setStatus(OperationStatus.CONFIRMED);
        return mapToResponse(operationRepository.save(operation));
    }

    @Override
    @Transactional
    public OperationResponse cancel(Long operationId, CancelOperationRequest request) {
        Operation operation = findOperationEntity(operationId);
        if (operation.getStatus() == OperationStatus.CANCELLED) {
            throw new ResponseStatusException(BAD_REQUEST, "Operacija je već otkazana.");
        }

        operation.setStatus(OperationStatus.CANCELLED);
        operation.setCancelledAt(request != null && request.getCancelledAt() != null
                ? request.getCancelledAt()
                : LocalDateTime.now());
        return mapToResponse(operationRepository.save(operation));
    }

    @Override
    public List<OperationResponse> findAllForUser(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ResponseStatusException(NOT_FOUND, "Korisnik nije pronađen.");
        }

        return operationRepository.findAll().stream()
                .filter(operation -> canAccessOperation(user, operation))
                .sorted(Comparator.comparing(Operation::getScheduledAt))
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public OperationResponse findById(Long operationId, String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ResponseStatusException(NOT_FOUND, "Korisnik nije pronađen.");
        }

        Operation operation = findOperationEntity(operationId);
        if (!canAccessOperationDetails(user, operation)) {
            throw new ResponseStatusException(NOT_FOUND, "Operacija nije pronađena.");
        }

        return mapToResponse(operation);
    }

    @Override
    @Transactional
    public PatientResponse addReport(Long operationId, CreateOperationReportRequest request, String username) {
        Operation operation = findOperationEntity(operationId);
        if (operation.getStatus() != OperationStatus.CONFIRMED) {
            throw new ResponseStatusException(BAD_REQUEST, "Operativni izveštaj može se dodati samo za potvrđenu operaciju.");
        }
        if (reportRepository.existsByOperationId(operationId)) {
            throw new ResponseStatusException(BAD_REQUEST, "Izveštaj za ovu operaciju već postoji.");
        }
        if (request == null || request.getDoctorId() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Lekar koji unosi operativni izveštaj je obavezan.");
        }
        if (request.getFindingText() == null || request.getFindingText().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Tekst operativnog izveštaja je obavezan.");
        }

        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ResponseStatusException(NOT_FOUND, "Korisnik nije pronađen.");
        }
        if (!(user.getWorker() instanceof Doctor currentDoctor)) {
            throw new ResponseStatusException(BAD_REQUEST, "Operativni izveštaj može dodati samo lekar.");
        }

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Lekar nije pronađen."));
        if (!doctor.getId().equals(currentDoctor.getId())) {
            throw new ResponseStatusException(BAD_REQUEST, "Možeš dodati samo izveštaj potpisan sopstvenim nalogom.");
        }
        boolean assignedDoctor = operation.getDoctors().stream()
                .anyMatch(operationDoctor -> operationDoctor.getId().equals(doctor.getId()));
        if (!assignedDoctor) {
            throw new ResponseStatusException(BAD_REQUEST, "Operativni izveštaj može dodati samo lekar iz operativnog tima.");
        }

        LocalDateTime performedAt = request.getPerformedAt() != null ? request.getPerformedAt() : LocalDateTime.now();

        Report report = new Report();
        report.setDoctor(doctor);
        report.setFindingText(request.getFindingText());
        report.setCreatedAt(performedAt);
        report.setMedicalRecord(operation.getPatient().getMedicalRecord());
        report.setOperation(operation);

        operation.getPatient().getMedicalRecord().getReports().add(report);
        reportRepository.save(report);
        operation.setStatus(OperationStatus.COMPLETED);
        operationRepository.save(operation);

        return mapToPatientResponse(operation.getPatient());
    }

    private Operation findOperationEntity(Long operationId) {
        return operationRepository.findById(operationId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Operacija nije pronađena."));
    }

    private Room resolveOperationRoom(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Sala nije pronađena."));
        if (room.getRoomType() != RoomType.HALL) {
            throw new ResponseStatusException(BAD_REQUEST, "Operacija može biti planirana samo u sali.");
        }
        return room;
    }

    private List<Doctor> resolveDoctors(List<Long> doctorIds) {
        Set<Long> uniqueIds = new LinkedHashSet<>(doctorIds);
        return uniqueIds.stream()
                .map(id -> doctorRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Lekar nije pronađen: " + id)))
                .toList();
    }

    private List<MedicalTechnician> resolveNurses(List<Long> nurseIds) {
        Set<Long> uniqueIds = new LinkedHashSet<>(nurseIds);
        return uniqueIds.stream()
                .map(id -> medicalTechnicianRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Medicinska sestra/tehničar nije pronađen: " + id)))
                .toList();
    }

    private void validateOperationTeam(List<Doctor> doctors, List<MedicalTechnician> nurses) {
        if (doctors.size() < 2) {
            throw new ResponseStatusException(BAD_REQUEST, "Operacija mora imati najmanje dva lekara.");
        }
        if (nurses.size() < 2) {
            throw new ResponseStatusException(BAD_REQUEST, "Operacija mora imati najmanje dve medicinske sestre/tehničara.");
        }
        if (doctors.stream().noneMatch(this::isOrlDoctor)) {
            throw new ResponseStatusException(BAD_REQUEST, "Među lekarima mora postojati najmanje jedan ORL specijalista.");
        }
        if (doctors.stream().noneMatch(this::isAnesthesiologist)) {
            throw new ResponseStatusException(BAD_REQUEST, "Među lekarima mora postojati najmanje jedan anesteziolog.");
        }
        if (nurses.stream().noneMatch(this::isAnesthesiaNurse)) {
            throw new ResponseStatusException(BAD_REQUEST, "Među sestrama/tehničarima mora postojati najmanje jedan anestezičar.");
        }
        if (nurses.stream().noneMatch(this::isInstrumentNurse)) {
            throw new ResponseStatusException(BAD_REQUEST, "Među sestrama/tehničarima mora postojati najmanje jedna instrumentarka.");
        }
    }

    private void validateAvailability(
            List<Doctor> doctors,
            List<MedicalTechnician> nurses,
            Patient patient,
            Room room,
            LocalDateTime start,
            LocalDateTime end,
            Long currentOperationId
    ) {
        for (Doctor doctor : doctors) {
            boolean busyWithExamination = examinationRepository.findAllByDoctorIdAndStatus(doctor.getId(), ExaminationStatus.SCHEDULED).stream()
                    .anyMatch(existing -> intervalsOverlap(start, end, existing.getScheduledAt(), existing.getPlannedEndAt()));
            if (busyWithExamination) {
                throw new ResponseStatusException(BAD_REQUEST, "Lekar " + fullName(doctor) + " ima drugi zakazan termin u tom intervalu.");
            }
        }

        for (MedicalTechnician nurse : nurses) {
            boolean busyWithExamination = examinationRepository.findAllByNurseIdAndStatus(nurse.getId(), ExaminationStatus.SCHEDULED).stream()
                    .anyMatch(existing -> intervalsOverlap(start, end, existing.getScheduledAt(), existing.getPlannedEndAt()));
            if (busyWithExamination) {
                throw new ResponseStatusException(BAD_REQUEST, "Sestra/tehničar " + fullName(nurse) + " ima drugi zakazan termin u tom intervalu.");
            }
        }

        boolean patientBusyWithExamination = examinationRepository.findAllByPatientIdAndStatus(patient.getId(), ExaminationStatus.SCHEDULED).stream()
                .anyMatch(existing -> intervalsOverlap(start, end, existing.getScheduledAt(), existing.getPlannedEndAt()));
        if (patientBusyWithExamination) {
            throw new ResponseStatusException(BAD_REQUEST, "Pacijent ima drugi zakazan pregled u tom vremenskom intervalu.");
        }

        List<Operation> activeOperations = operationRepository.findAllByStatusIn(List.of(
                OperationStatus.PENDING_CONFIRMATION,
                OperationStatus.CONFIRMED
        ));

        for (Operation existing : activeOperations) {
            if (currentOperationId != null && currentOperationId.equals(existing.getId())) {
                continue;
            }
            if (!intervalsOverlap(start, end, existing.getScheduledAt(), existing.getPlannedEndAt())) {
                continue;
            }

            if (existing.getPatient().getId().equals(patient.getId())) {
                throw new ResponseStatusException(BAD_REQUEST, "Pacijent već ima planiranu operaciju u tom vremenskom intervalu.");
            }
            if (existing.getRoom().getId().equals(room.getId())) {
                throw new ResponseStatusException(BAD_REQUEST, "Sala je već zauzeta u tom vremenskom intervalu.");
            }
            if (existing.getDoctors().stream().anyMatch(existingDoctor -> doctors.stream().anyMatch(doctor -> doctor.getId().equals(existingDoctor.getId())))) {
                throw new ResponseStatusException(BAD_REQUEST, "Najmanje jedan lekar iz tima je već angažovan na drugoj operaciji u tom terminu.");
            }
            if (existing.getNurses().stream().anyMatch(existingNurse -> nurses.stream().anyMatch(nurse -> nurse.getId().equals(existingNurse.getId())))) {
                throw new ResponseStatusException(BAD_REQUEST, "Najmanje jedna sestra/tehničar iz tima je već angažovana na drugoj operaciji u tom terminu.");
            }
        }
    }

    private OperationResponse mapToResponse(Operation operation) {
        PreoperativeStatusSnapshot preoperativeStatus = resolvePreoperativeStatus(operation);
        Report report = preoperativeStatus.report();
        PreoperativeExamination examination = preoperativeStatus.examination();
        boolean preoperativeApproved = preoperativeStatus.approved();

        OperationResponse response = new OperationResponse();
        response.setId(operation.getId());
        response.setPatientId(operation.getPatient().getId());
        response.setPatientName(fullName(operation.getPatient()));
        response.setScheduledById(operation.getScheduledBy().getId());
        response.setScheduledByName(fullName(operation.getScheduledBy()));
        response.setRoomId(operation.getRoom().getId());
        response.setRoomLabel(operation.getRoom().getLabel());
        response.setPreoperativeExaminationId(examination != null ? examination.getId() : null);
        response.setPreoperativeScheduledAt(examination != null ? examination.getScheduledAt() : null);
        response.setScheduledAt(operation.getScheduledAt());
        response.setPlannedEndAt(operation.getPlannedEndAt());
        response.setDurationMinutes(operation.getDurationMinutes());
        response.setAdvanceAmount(operation.getAdvanceAmount());
        response.setAdvancePaid(operation.isAdvancePaid());
        response.setAdvancePaidAt(operation.getAdvancePaidAt());
        response.setCancelledAt(operation.getCancelledAt());
        response.setStatus(operation.getStatus());

        response.setDoctorIds(operation.getDoctors().stream().map(Doctor::getId).toList());
        response.setDoctorNames(operation.getDoctors().stream().map(this::fullName).toList());
        response.setNurseIds(operation.getNurses().stream().map(MedicalTechnician::getId).toList());
        response.setNurseNames(operation.getNurses().stream().map(this::fullName).toList());

        if (report != null) {
            response.setPreoperativeReportCreatedAt(report.getCreatedAt());
            response.setPreoperativeDoctorName(report.getDoctor() != null ? fullName(report.getDoctor()) : null);
            response.setPreoperativeApproved(preoperativeApproved);
            response.setPreoperativeOpinion(report.getFindingText());
        } else if (examination != null) {
            response.setPreoperativeDoctorName(examination.getDoctor() != null ? fullName(examination.getDoctor()) : null);
        }

        response.setReadyForConfirmation(operation.isAdvancePaid() && preoperativeApproved);
        reportRepository.findByOperationId(operation.getId()).ifPresent(operationReport -> {
            response.setReportId(operationReport.getId());
            response.setReportCreatedAt(operationReport.getCreatedAt());
            response.setReportDoctorName(operationReport.getDoctor() != null ? fullName(operationReport.getDoctor()) : null);
            response.setReportFindingText(operationReport.getFindingText());
        });
        return response;
    }

    private PreoperativeStatusSnapshot resolvePreoperativeStatus(Operation operation) {
        List<PreoperativeExamination> preoperativeExaminations = examinationRepository.findAllByPatientId(operation.getPatient().getId()).stream()
                .filter(PreoperativeExamination.class::isInstance)
                .map(PreoperativeExamination.class::cast)
                .filter(examination -> examination.getStatus() != ExaminationStatus.CANCELLED)
                .filter(examination -> examination.getOperation() != null)
                .filter(examination -> examination.getOperation().getId().equals(operation.getId()))
                .sorted(Comparator.comparing(PreoperativeExamination::getScheduledAt).reversed())
                .toList();

        PreoperativeExamination latest = preoperativeExaminations.isEmpty() ? null : preoperativeExaminations.get(0);
        Report latestReport = latest != null ? reportRepository.findByExaminationId(latest.getId()).orElse(null) : null;
        boolean approved = latestReport != null
                && latestReport.getDoctor() != null
                && isAnesthesiologist(latestReport.getDoctor())
                && Boolean.TRUE.equals(latestReport.getApprovedForOperation());
        return new PreoperativeStatusSnapshot(latest, latestReport, approved);
    }

    private boolean canAccessOperation(User user, Operation operation) {
        boolean admin = user.getRoles().stream().anyMatch(role -> "ROLE_ADMIN".equals(role.getName()));
        if (admin) {
            return true;
        }

        if (user.getPatient() != null) {
            return (operation.getStatus() == OperationStatus.CONFIRMED || operation.getStatus() == OperationStatus.COMPLETED)
                    && operation.getPatient().getId().equals(user.getPatient().getId());
        }

        if (user.getWorker() instanceof Doctor doctor) {
            return (operation.getStatus() == OperationStatus.CONFIRMED || operation.getStatus() == OperationStatus.COMPLETED)
                    && operation.getDoctors().stream().anyMatch(operationDoctor -> operationDoctor.getId().equals(doctor.getId()));
        }

        return false;
    }

    private boolean canAccessOperationDetails(User user, Operation operation) {
        if (canAccessOperation(user, operation)) {
            return true;
        }

        if (user.getWorker() instanceof Doctor doctor) {
            return operation.getDoctors().stream().anyMatch(operationDoctor -> operationDoctor.getId().equals(doctor.getId()));
        }

        return false;
    }

    private PatientResponse mapToPatientResponse(Patient patient) {
        PatientResponse response = new PatientResponse();
        response.setId(patient.getId());
        response.setJmbg(patient.getJmbg());
        response.setFirstName(patient.getFirstName());
        response.setLastName(patient.getLastName());
        response.setEmail(patient.getEmail());
        response.setPhone(patient.getPhone());
        response.setGender(patient.getGender());
        if (patient.getMedicalRecord() != null) {
            response.setMedicalRecordId(patient.getMedicalRecord().getId());
            response.setMedicalRecordCreatedAt(patient.getMedicalRecord().getCreatedAt());
            response.setReports(patient.getMedicalRecord().getReports().stream()
                    .sorted(Comparator.comparing(Report::getCreatedAt).reversed())
                    .map(this::mapReport)
                    .toList());
        }
        return response;
    }

    private ReportResponse mapReport(Report report) {
        ReportResponse response = new ReportResponse();
        response.setId(report.getId());
        response.setFindingText(report.getFindingText());
        response.setCreatedAt(report.getCreatedAt());
        response.setApprovedForOperation(report.getApprovedForOperation());
        if (report.getDoctor() != null) {
            response.setDoctorId(report.getDoctor().getId());
            response.setDoctorName(report.getDoctor().getFirstName() + " " + report.getDoctor().getLastName());
        }
        return response;
    }

    private boolean intervalsOverlap(LocalDateTime startA, LocalDateTime endA, LocalDateTime startB, LocalDateTime endB) {
        return startA.isBefore(endB) && endA.isAfter(startB);
    }

    private boolean isOrlDoctor(Doctor doctor) {
        return normalized(doctor.getSpecialization()).contains("orl")
                || normalized(doctor.getSpecialization()).contains("otorino");
    }

    private boolean isAnesthesiologist(Doctor doctor) {
        return normalized(doctor.getSpecialization()).contains("anestezio");
    }

    private boolean isAnesthesiaNurse(MedicalTechnician nurse) {
        return normalized(nurse.getProfile()).contains("anest");
    }

    private boolean isInstrumentNurse(MedicalTechnician nurse) {
        return normalized(nurse.getProfile()).contains("instrument");
    }

    private String normalized(String value) {
        if (value == null) {
            return "";
        }

        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }

    private String fullName(Patient patient) {
        return patient.getFirstName() + " " + patient.getLastName();
    }

    private String fullName(AdministrativeWorker worker) {
        return worker.getFirstName() + " " + worker.getLastName();
    }

    private String fullName(Doctor worker) {
        return worker.getFirstName() + " " + worker.getLastName();
    }

    private String fullName(MedicalTechnician worker) {
        return worker.getFirstName() + " " + worker.getLastName();
    }

    private record PreoperativeStatusSnapshot(
            PreoperativeExamination examination,
            Report report,
            boolean approved
    ) {}
}
