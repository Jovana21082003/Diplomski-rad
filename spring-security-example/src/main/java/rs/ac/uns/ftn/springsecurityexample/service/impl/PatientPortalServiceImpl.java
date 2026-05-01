package rs.ac.uns.ftn.springsecurityexample.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.springsecurityexample.dto.ExaminationResponse;
import rs.ac.uns.ftn.springsecurityexample.dto.PatientResponse;
import rs.ac.uns.ftn.springsecurityexample.model.Patient;
import rs.ac.uns.ftn.springsecurityexample.repository.ExaminationRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.PatientRepository;
import rs.ac.uns.ftn.springsecurityexample.service.ExaminationManagementService;
import rs.ac.uns.ftn.springsecurityexample.service.PatientManagementService;
import rs.ac.uns.ftn.springsecurityexample.service.PatientPortalService;

import java.util.Comparator;
import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly = true)
public class PatientPortalServiceImpl implements PatientPortalService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private ExaminationRepository examinationRepository;

    @Autowired
    private PatientManagementService patientManagementService;

    @Autowired
    private ExaminationManagementService examinationManagementService;

    @Override
    public PatientResponse getCurrentPatient(String username) {
        Patient patient = findPatientByUsername(username);
        return patientManagementService.findById(patient.getId());
    }

    @Override
    public List<ExaminationResponse> getCurrentPatientExaminations(String username) {
        Patient patient = findPatientByUsername(username);
        return examinationRepository.findAllByPatientId(patient.getId()).stream()
                .sorted(Comparator.comparing(examination -> examination.getScheduledAt(), Comparator.reverseOrder()))
                .map(examination -> examinationManagementService.findById(examination.getId()))
                .toList();
    }

    private Patient findPatientByUsername(String username) {
        return patientRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Pacijent nije pronadjen za ulogovanog korisnika."));
    }
}
