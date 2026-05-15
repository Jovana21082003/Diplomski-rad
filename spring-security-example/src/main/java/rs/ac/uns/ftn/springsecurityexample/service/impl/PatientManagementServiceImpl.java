package rs.ac.uns.ftn.springsecurityexample.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.springsecurityexample.dto.CreatePatientRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateReportRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.PatientResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.ReportResponse;
import rs.ac.uns.ftn.springsecurityexample.model.Doctor;
import rs.ac.uns.ftn.springsecurityexample.model.MedicalRecord;
import rs.ac.uns.ftn.springsecurityexample.model.Patient;
import rs.ac.uns.ftn.springsecurityexample.model.Report;
import rs.ac.uns.ftn.springsecurityexample.repository.DoctorRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.PatientRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.ReportRepository;
import rs.ac.uns.ftn.springsecurityexample.service.PatientManagementService;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly = true)
public class PatientManagementServiceImpl implements PatientManagementService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Override
    @Transactional
    public PatientResponse createPatient(CreatePatientRequest request) {
        validatePatientRequest(request);

        if (patientRepository.existsByJmbg(request.getJmbg())) {
            throw new ResponseStatusException(BAD_REQUEST, "Pacijent sa ovim JMBG-om vec postoji.");
        }

        Patient patient = new Patient();
        patient.setJmbg(request.getJmbg());
        patient.setFirstName(request.getFirstName());
        patient.setLastName(request.getLastName());
        patient.setEmail(request.getEmail());
        patient.setPhone(request.getPhone());
        patient.setGender(request.getGender());

        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setPatient(patient);
        medicalRecord.setCreatedAt(LocalDateTime.now());
        patient.setMedicalRecord(medicalRecord);

        return mapToResponse(patientRepository.save(patient));
    }

    @Override
    public PatientResponse findById(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Pacijent nije pronadjen."));
        return mapToResponse(patient);
    }

    @Override
    public PatientResponse findByJmbg(String jmbg) {
        Patient patient = patientRepository.findByJmbg(jmbg)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Pacijent nije pronadjen."));
        return mapToResponse(patient);
    }

    @Override
    public List<PatientResponse> findAll() {
        return patientRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public PatientResponse addReport(Long patientId, CreateReportRequest request) {
        if (request.getFindingText() == null || request.getFindingText().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Tekst izvestaja je obavezan.");
        }
        if (request.getDoctorId() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Lekar koji izdaje izvestaj je obavezan.");
        }

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Pacijent nije pronadjen."));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Lekar nije pronadjen."));

        Report report = new Report();
        report.setFindingText(request.getFindingText());
        report.setCreatedAt(LocalDateTime.now());
        report.setDoctor(doctor);
        report.setMedicalRecord(patient.getMedicalRecord());

        patient.getMedicalRecord().getReports().add(report);
        reportRepository.save(report);

        return mapToResponse(patientRepository.findById(patientId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Pacijent nije pronadjen.")));
    }

    private void validatePatientRequest(CreatePatientRequest request) {
        if (request.getJmbg() == null || request.getJmbg().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "JMBG je obavezan.");
        }
        if (request.getFirstName() == null || request.getFirstName().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Ime pacijenta je obavezno.");
        }
        if (request.getLastName() == null || request.getLastName().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Prezime pacijenta je obavezno.");
        }
        if (request.getGender() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Pol pacijenta je obavezan.");
        }
    }

    private PatientResponse mapToResponse(Patient patient) {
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
}
