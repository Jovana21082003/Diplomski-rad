package rs.ac.uns.ftn.springsecurityexample.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateExaminationTypeRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.ExaminationTypeResponse;
import rs.ac.uns.ftn.springsecurityexample.model.ExaminationType;
import rs.ac.uns.ftn.springsecurityexample.repository.ExaminationTypeRepository;
import rs.ac.uns.ftn.springsecurityexample.service.ExaminationTypeManagementService;

import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly = true)
public class ExaminationTypeManagementServiceImpl implements ExaminationTypeManagementService {

    @Autowired
    private ExaminationTypeRepository examinationTypeRepository;

    @Override
    @Transactional
    public ExaminationTypeResponse create(CreateExaminationTypeRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Naziv vrste pregleda je obavezan.");
        }
        if (request.getDurationMinutes() == null || request.getDurationMinutes() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "Trajanje vrste pregleda mora biti veci broj minuta od nule.");
        }

        ExaminationType examinationType = new ExaminationType();
        examinationType.setName(request.getName());
        examinationType.setDescription(request.getDescription());
        examinationType.setDurationMinutes(request.getDurationMinutes());
        return mapToResponse(examinationTypeRepository.save(examinationType));
    }

    @Override
    public List<ExaminationTypeResponse> findAll() {
        return examinationTypeRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    private ExaminationTypeResponse mapToResponse(ExaminationType examinationType) {
        ExaminationTypeResponse response = new ExaminationTypeResponse();
        response.setId(examinationType.getId());
        response.setName(examinationType.getName());
        response.setDescription(examinationType.getDescription());
        response.setDurationMinutes(examinationType.getDurationMinutes());
        return response;
    }
}
