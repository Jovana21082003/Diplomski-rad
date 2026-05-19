package rs.ac.uns.ftn.springsecurityexample.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.springsecurityexample.dto.CancelExaminationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CompleteExaminationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateExaminationRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateExaminationReportRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.ExaminationResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.PatientResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.ReportResponse;
import rs.ac.uns.ftn.springsecurityexample.model.*;
import rs.ac.uns.ftn.springsecurityexample.repository.AdministrativeWorkerRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.DoctorRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.RoomRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.ExaminationRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.ExaminationTypeRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.MedicalTechnicianRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.OperationRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.PatientRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.ReportRepository;
import rs.ac.uns.ftn.springsecurityexample.service.ExaminationManagementService;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly = true)
public class ExaminationManagementServiceImpl implements ExaminationManagementService {

    @Autowired
    private ExaminationRepository examinationRepository;

    @Autowired
    private AdministrativeWorkerRepository administrativeWorkerRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private MedicalTechnicianRepository medicalTechnicianRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private ExaminationTypeRepository examinationTypeRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private OperationRepository operationRepository;

    @Override
    @Transactional
    public ExaminationResponse schedule(CreateExaminationRequest request) {
        validateRequest(request);

        AdministrativeWorker scheduledBy = administrativeWorkerRepository.findById(request.getScheduledById())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Administrativni radnik nije pronadjen."));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Lekar nije pronadjen."));

        MedicalTechnician nurse = null;
        if (request.getNurseId() != null) {
            nurse = medicalTechnicianRepository.findById(request.getNurseId())
                    .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Medicinski tehnicar nije pronadjen."));
        }

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Pacijent nije pronadjen."));

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Prostorija nije pronadjena."));
        if (room.getRoomType() != RoomType.ORDINATION) {
            throw new ResponseStatusException(BAD_REQUEST, "Pregled se moze obaviti samo u ordinaciji.");
        }
        if (doctor.getDepartment() == null || !doctor.getDepartment().getId().equals(room.getDepartment().getId())) {
            throw new ResponseStatusException(BAD_REQUEST, "Lekar ne radi na odeljenju kome pripada izabrana ordinacija.");
        }
        if (nurse != null && (nurse.getDepartment() == null || !nurse.getDepartment().getId().equals(room.getDepartment().getId()))) {
            throw new ResponseStatusException(BAD_REQUEST, "Medicinska sestra/tehnicar ne radi na odeljenju kome pripada izabrana ordinacija.");
        }
        if (request.getExaminationKind() == ExaminationKind.PREOPERATIVE && !isAnesthesiologist(doctor)) {
            throw new ResponseStatusException(BAD_REQUEST, "Preoperativni pregled mora biti dodeljen anesteziologu.");
        }

        Examination examination = buildExamination(request);
        if (examination instanceof PreoperativeExamination preoperativeExamination) {
            Operation operation = operationRepository.findById(request.getOperationId())
                    .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Operacija nije pronadjena."));
            if (!operation.getPatient().getId().equals(patient.getId())) {
                throw new ResponseStatusException(BAD_REQUEST, "Preoperativni pregled mora biti vezan za operaciju istog pacijenta.");
            }
            if (operation.getStatus() != OperationStatus.PENDING_CONFIRMATION) {
                throw new ResponseStatusException(BAD_REQUEST, "Preoperativni pregled se moze vezati samo za operaciju koja ceka potvrdu.");
            }
            preoperativeExamination.setOperation(operation);
        }
        validateScheduleAvailability(doctor, nurse, patient, room, request.getScheduledAt(), examination.getPlannedEndAt());
        examination.setScheduledBy(scheduledBy);
        examination.setDoctor(doctor);
        examination.setNurse(nurse);
        examination.setPatient(patient);
        examination.setRoom(room);
        examination.setScheduledAt(request.getScheduledAt());
        examination.setStatus(ExaminationStatus.SCHEDULED);

        return mapToResponse(examinationRepository.save(examination));
    }

    @Override
    @Transactional
    public ExaminationResponse cancel(Long examinationId, CancelExaminationRequest request) {
        Examination examination = findExamination(examinationId);
        if (examination.getStatus() != ExaminationStatus.SCHEDULED) {
            throw new ResponseStatusException(BAD_REQUEST, "Samo zakazan pregled moze biti otkazan.");
        }

        LocalDateTime cancelledAt = request != null && request.getCancelledAt() != null
                ? request.getCancelledAt()
                : LocalDateTime.now();

        examination.setCancelledAt(cancelledAt);
        examination.setStatus(ExaminationStatus.CANCELLED);
        return mapToResponse(examinationRepository.save(examination));
    }

    @Override
    @Transactional
    public ExaminationResponse complete(Long examinationId, CompleteExaminationRequest request) {
        Examination examination = findExamination(examinationId);
        if (examination.getStatus() != ExaminationStatus.SCHEDULED) {
            throw new ResponseStatusException(BAD_REQUEST, "Samo zakazan pregled moze biti zavrsen.");
        }
        if (request == null || request.getDoctorId() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Lekar koji zavrsava pregled je obavezan.");
        }
        if (request.getFindingText() == null || request.getFindingText().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Tekst izvestaja je obavezan za zavrsavanje pregleda.");
        }
        if (examination.getExaminationKind() == ExaminationKind.PREOPERATIVE && request.getApprovedForOperation() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Za preoperativni pregled lekar mora potvrditi da li je pacijent odobren za operaciju.");
        }
        if (reportRepository.existsByExaminationId(examinationId)) {
            throw new ResponseStatusException(BAD_REQUEST, "Izvestaj za ovaj pregled vec postoji.");
        }

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Lekar nije pronadjen."));
        if (!doctor.getId().equals(examination.getDoctor().getId())) {
            throw new ResponseStatusException(BAD_REQUEST, "Pregled moze da zavrsi samo lekar kome je dodeljen.");
        }

        LocalDateTime performedAt = request != null && request.getPerformedAt() != null
                ? request.getPerformedAt()
                : LocalDateTime.now();

        Report report = new Report();
        report.setDoctor(doctor);
        report.setFindingText(request.getFindingText());
        report.setCreatedAt(performedAt);
        report.setApprovedForOperation(examination.getExaminationKind() == ExaminationKind.PREOPERATIVE
                ? request.getApprovedForOperation()
                : null);
        report.setMedicalRecord(examination.getPatient().getMedicalRecord());
        report.setExamination(examination);

        examination.getPatient().getMedicalRecord().getReports().add(report);
        examination.setPerformedAt(performedAt);
        examination.setStatus(ExaminationStatus.COMPLETED);
        reportRepository.save(report);
        return mapToResponse(examinationRepository.save(examination));
    }

    @Override
    @Transactional
    public PatientResponse addReport(Long examinationId, CreateExaminationReportRequest request) {
        Examination examination = findExamination(examinationId);
        if (examination.getStatus() != ExaminationStatus.COMPLETED) {
            throw new ResponseStatusException(BAD_REQUEST, "Izvestaj se moze dodati samo za zavrsen pregled.");
        }
        if (reportRepository.existsByExaminationId(examinationId)) {
            throw new ResponseStatusException(BAD_REQUEST, "Izvestaj za ovaj pregled vec postoji.");
        }
        if (request.getDoctorId() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Lekar koji izdaje izvestaj je obavezan.");
        }
        if (request.getFindingText() == null || request.getFindingText().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Tekst izvestaja je obavezan.");
        }

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Lekar nije pronadjen."));
        if (!doctor.getId().equals(examination.getDoctor().getId())) {
            throw new ResponseStatusException(BAD_REQUEST, "Izvestaj moze da doda samo lekar koji je obavio pregled.");
        }

        Report report = new Report();
        report.setDoctor(doctor);
        report.setFindingText(request.getFindingText());
        report.setCreatedAt(LocalDateTime.now());
        report.setMedicalRecord(examination.getPatient().getMedicalRecord());
        report.setExamination(examination);

        examination.getPatient().getMedicalRecord().getReports().add(report);
        reportRepository.save(report);

        return mapToPatientResponse(examination.getPatient());
    }

    @Override
    public List<ExaminationResponse> findAll() {
        return examinationRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public ExaminationResponse findById(Long examinationId) {
        return mapToResponse(findExamination(examinationId));
    }

    private Examination findExamination(Long examinationId) {
        return examinationRepository.findById(examinationId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Pregled nije pronadjen."));
    }

    private void validateRequest(CreateExaminationRequest request) {
        if (request.getScheduledById() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Administrativni radnik je obavezan.");
        }
        if (request.getPatientId() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Pacijent je obavezan.");
        }
        if (request.getDoctorId() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Lekar je obavezan.");
        }
        if (request.getExaminationKind() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Tip pregleda je obavezan.");
        }
        if (request.getRoomId() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Ordinacija je obavezna.");
        }
        if (request.getScheduledAt() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Datum i vreme pregleda su obavezni.");
        }
        if (request.getScheduledAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(BAD_REQUEST, "Termin pregleda mora biti u buducnosti.");
        }
        switch (request.getExaminationKind()) {
            case GENERAL -> {
                if (request.getExaminationTypeId() == null) {
                    throw new ResponseStatusException(BAD_REQUEST, "Vrsta pregleda je obavezna za opsti pregled.");
                }
            }
            case PREOPERATIVE -> {
                if (request.getDurationMinutes() == null || request.getDurationMinutes() <= 0) {
                    throw new ResponseStatusException(BAD_REQUEST, "Trajanje preoperativnog pregleda mora biti veci broj minuta od nule.");
                }
                if (request.getOperationMessage() == null || request.getOperationMessage().isBlank()) {
                    throw new ResponseStatusException(BAD_REQUEST, "Poruka za operaciju je obavezna za preoperativni pregled.");
                }
                if (request.getAsaClassification() == null) {
                    throw new ResponseStatusException(BAD_REQUEST, "ASA klasifikacija je obavezna za preoperativni pregled.");
                }
                if (request.getOperationId() == null) {
                    throw new ResponseStatusException(BAD_REQUEST, "Preoperativni pregled mora biti vezan za konkretnu operaciju.");
                }
            }
        }
    }

    private Examination buildExamination(CreateExaminationRequest request) {
        return switch (request.getExaminationKind()) {
            case GENERAL -> {
                ExaminationType examinationType = examinationTypeRepository.findById(request.getExaminationTypeId())
                        .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Vrsta pregleda nije pronadjena."));
                GeneralExamination examination = new GeneralExamination();
                examination.setExaminationKind(ExaminationKind.GENERAL);
                examination.setExaminationType(examinationType);
                examination.setPlannedEndAt(request.getScheduledAt().plusMinutes(examinationType.getDurationMinutes()));
                yield examination;
            }
            case PREOPERATIVE -> {
                PreoperativeExamination examination = new PreoperativeExamination();
                examination.setExaminationKind(ExaminationKind.PREOPERATIVE);
                examination.setOperationMessage(request.getOperationMessage());
                examination.setAsaClassification(request.getAsaClassification());
                examination.setPlannedEndAt(request.getScheduledAt().plusMinutes(request.getDurationMinutes()));
                yield examination;
            }
        };
    }

    private void validateScheduleAvailability(
            Doctor doctor,
            MedicalTechnician nurse,
            Patient patient,
            Room room,
            LocalDateTime newStart,
            LocalDateTime newEnd
    ) {
        boolean doctorBusy = examinationRepository.findAllByDoctorIdAndStatus(doctor.getId(), ExaminationStatus.SCHEDULED).stream()
                .anyMatch(existing -> intervalsOverlap(newStart, newEnd, existing.getScheduledAt(), existing.getPlannedEndAt()));
        if (doctorBusy) {
            throw new ResponseStatusException(BAD_REQUEST, "Lekar vec ima drugi zakazan pregled u tom vremenskom intervalu.");
        }

        if (nurse != null) {
            boolean nurseBusy = examinationRepository.findAllByNurseIdAndStatus(nurse.getId(), ExaminationStatus.SCHEDULED).stream()
                    .anyMatch(existing -> intervalsOverlap(newStart, newEnd, existing.getScheduledAt(), existing.getPlannedEndAt()));
            if (nurseBusy) {
                throw new ResponseStatusException(BAD_REQUEST, "Medicinski tehnicar/sestra vec ima drugi zakazan pregled u tom vremenskom intervalu.");
            }
        }

        boolean patientBusy = examinationRepository.findAllByPatientIdAndStatus(patient.getId(), ExaminationStatus.SCHEDULED).stream()
                .anyMatch(existing -> intervalsOverlap(newStart, newEnd, existing.getScheduledAt(), existing.getPlannedEndAt()));
        if (patientBusy) {
            throw new ResponseStatusException(BAD_REQUEST, "Pacijent vec ima drugi zakazan pregled u tom vremenskom intervalu.");
        }

        boolean roomBusy = examinationRepository.findAllByRoomIdAndStatus(room.getId(), ExaminationStatus.SCHEDULED).stream()
                .anyMatch(existing -> intervalsOverlap(newStart, newEnd, existing.getScheduledAt(), existing.getPlannedEndAt()));
        if (roomBusy) {
            throw new ResponseStatusException(BAD_REQUEST, "Ordinacija je vec zauzeta u tom vremenskom intervalu.");
        }
    }

    private boolean intervalsOverlap(LocalDateTime startA, LocalDateTime endA, LocalDateTime startB, LocalDateTime endB) {
        return startA.isBefore(endB) && endA.isAfter(startB);
    }

    private ExaminationResponse mapToResponse(Examination examination) {
        ExaminationResponse response = new ExaminationResponse();
        response.setId(examination.getId());
        response.setScheduledAt(examination.getScheduledAt());
        response.setPlannedEndAt(examination.getPlannedEndAt());
        response.setCancelledAt(examination.getCancelledAt());
        response.setPerformedAt(examination.getPerformedAt());
        response.setExaminationKind(examination.getExaminationKind());
        response.setStatus(examination.getStatus());
        response.setPatientId(examination.getPatient().getId());
        response.setPatientName(examination.getPatient().getFirstName() + " " + examination.getPatient().getLastName());
        response.setDoctorId(examination.getDoctor().getId());
        response.setDoctorName(examination.getDoctor().getFirstName() + " " + examination.getDoctor().getLastName());
        response.setScheduledById(examination.getScheduledBy().getId());
        response.setScheduledByName(examination.getScheduledBy().getFirstName() + " " + examination.getScheduledBy().getLastName());
        response.setRoomId(examination.getRoom().getId());
        response.setRoomLabel(examination.getRoom().getLabel());
        response.setDepartmentId(examination.getRoom().getDepartment().getId());
        response.setDepartmentName(examination.getRoom().getDepartment().getName());

        if (examination instanceof GeneralExamination generalExamination) {
            response.setExaminationTypeId(generalExamination.getExaminationType().getId());
            response.setExaminationTypeName(generalExamination.getExaminationType().getName());
        }

        if (examination instanceof PreoperativeExamination preoperativeExamination) {
            response.setOperationId(preoperativeExamination.getOperation() != null ? preoperativeExamination.getOperation().getId() : null);
            response.setOperationMessage(preoperativeExamination.getOperationMessage());
            response.setAsaClassification(preoperativeExamination.getAsaClassification());
        }

        if (examination.getReport() != null) {
            response.setReportId(examination.getReport().getId());
            response.setReportCreatedAt(examination.getReport().getCreatedAt());
            response.setApprovedForOperation(examination.getReport().getApprovedForOperation());
        }

        if (examination.getNurse() != null) {
            response.setNurseId(examination.getNurse().getId());
            response.setNurseName(examination.getNurse().getFirstName() + " " + examination.getNurse().getLastName());
        }

        return response;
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

    private boolean isAnesthesiologist(Doctor doctor) {
        String specialization = doctor.getSpecialization();
        return specialization != null && specialization.toLowerCase().contains("anestezio");
    }
}
