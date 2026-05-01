package rs.ac.uns.ftn.springsecurityexample.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateSalaryRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.SalaryResponse;
import rs.ac.uns.ftn.springsecurityexample.model.Accountant;
import rs.ac.uns.ftn.springsecurityexample.model.Salary;
import rs.ac.uns.ftn.springsecurityexample.model.Worker;
import rs.ac.uns.ftn.springsecurityexample.repository.AccountantRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.SalaryRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.WorkerRepository;
import rs.ac.uns.ftn.springsecurityexample.service.SalaryManagementService;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly = true)
public class SalaryManagementServiceImpl implements SalaryManagementService {

    @Autowired
    private SalaryRepository salaryRepository;

    @Autowired
    private WorkerRepository workerRepository;

    @Autowired
    private AccountantRepository accountantRepository;

    @Override
    @Transactional
    public SalaryResponse create(CreateSalaryRequest request) {
        validateRequest(request);

        Worker worker = workerRepository.findById(request.getWorkerId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Radnik nije pronadjen."));

        Accountant accountant = accountantRepository.findById(request.getAccountantId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Racunovodja nije pronadjen."));

        Salary salary = new Salary();
        salary.setWorker(worker);
        salary.setAccountant(accountant);
        salary.setAmount(request.getAmount());
        salary.setIssuedAt(request.getIssuedAt() != null ? request.getIssuedAt() : LocalDate.now());
        salary.setSalaryStatus(request.getSalaryStatus());

        return mapToResponse(salaryRepository.save(salary));
    }

    @Override
    public List<SalaryResponse> findAll(Long workerId) {
        List<Salary> salaries = workerId != null
                ? salaryRepository.findAllByWorkerIdOrderByIssuedAtDesc(workerId)
                : salaryRepository.findAll();

        return salaries.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private void validateRequest(CreateSalaryRequest request) {
        if (request.getWorkerId() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Radnik je obavezan.");
        }
        if (request.getAccountantId() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Racunovodja je obavezan.");
        }
        if (request.getAmount() == null || request.getAmount().signum() <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "Iznos plate mora biti veci od nule.");
        }
        if (request.getSalaryStatus() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Status plate je obavezan.");
        }
    }

    private SalaryResponse mapToResponse(Salary salary) {
        SalaryResponse response = new SalaryResponse();
        response.setSalaryId(salary.getSalaryId());
        response.setAmount(salary.getAmount());
        response.setIssuedAt(salary.getIssuedAt());
        response.setSalaryStatus(salary.getSalaryStatus());
        response.setWorkerId(salary.getWorker().getId());
        response.setWorkerName(salary.getWorker().getFirstName() + " " + salary.getWorker().getLastName());
        response.setAccountantId(salary.getAccountant().getId());
        response.setAccountantName(salary.getAccountant().getFirstName() + " " + salary.getAccountant().getLastName());
        return response;
    }
}
