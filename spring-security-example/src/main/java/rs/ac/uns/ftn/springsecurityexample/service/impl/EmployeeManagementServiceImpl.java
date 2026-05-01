package rs.ac.uns.ftn.springsecurityexample.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.springsecurityexample.dto.CreateEmployeeRequest;
import rs.ac.uns.ftn.springsecurityexample.dto.EmployeeResponse;
import rs.ac.uns.ftn.springsecurityexample.model.AdministrativeWorker;
import rs.ac.uns.ftn.springsecurityexample.model.Accountant;
import rs.ac.uns.ftn.springsecurityexample.model.Department;
import rs.ac.uns.ftn.springsecurityexample.model.Doctor;
import rs.ac.uns.ftn.springsecurityexample.model.EmployeeCategory;
import rs.ac.uns.ftn.springsecurityexample.model.MedicalStaff;
import rs.ac.uns.ftn.springsecurityexample.model.MedicalStaffType;
import rs.ac.uns.ftn.springsecurityexample.model.MedicalTechnician;
import rs.ac.uns.ftn.springsecurityexample.model.NonMedicalStaff;
import rs.ac.uns.ftn.springsecurityexample.model.NonMedicalStaffType;
import rs.ac.uns.ftn.springsecurityexample.model.Role;
import rs.ac.uns.ftn.springsecurityexample.model.User;
import rs.ac.uns.ftn.springsecurityexample.model.Worker;
import rs.ac.uns.ftn.springsecurityexample.repository.AdministrativeWorkerRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.AccountantRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.DepartmentRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.DoctorRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.MedicalTechnicianRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.RoleRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.UserRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.WorkerRepository;
import rs.ac.uns.ftn.springsecurityexample.service.EmployeeManagementService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly = true)
public class EmployeeManagementServiceImpl implements EmployeeManagementService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private WorkerRepository workerRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private MedicalTechnicianRepository medicalTechnicianRepository;

    @Autowired
    private AdministrativeWorkerRepository administrativeWorkerRepository;

    @Autowired
    private AccountantRepository accountantRepository;

    @Override
    @Transactional
    public EmployeeResponse createEmployee(CreateEmployeeRequest request) {
        validateRequest(request);

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ResponseStatusException(BAD_REQUEST, "Korisnicko ime vec postoji.");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(true);
        user.setRoles(resolveRoles(request));

        Worker worker = buildWorker(request);
        worker.setFirstName(request.getFirstName());
        worker.setLastName(request.getLastName());
        worker.setEmail(request.getEmail());

        if (request.getSupervisorId() != null) {
            Worker supervisor = workerRepository.findById(request.getSupervisorId())
                    .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Nadredjeni radnik nije pronadjen."));
            worker.setSupervisor(supervisor);
        }

        user.setWorker(worker);
        worker.setUser(user);

        userRepository.save(user);
        return mapToResponse(worker);
    }

    @Override
    public List<EmployeeResponse> findEmployees(EmployeeCategory employeeCategory, MedicalStaffType medicalStaffType, NonMedicalStaffType nonMedicalStaffType) {
        return workerRepository.findAll().stream()
                .filter(worker -> matchesCategory(worker, employeeCategory))
                .filter(worker -> matchesMedicalType(worker, medicalStaffType))
                .filter(worker -> matchesNonMedicalType(worker, nonMedicalStaffType))
                .sorted(Comparator.comparing(Worker::getFirstName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Worker::getLastName, String.CASE_INSENSITIVE_ORDER))
                .map(this::mapToResponse)
                .toList();
    }

    private void validateRequest(CreateEmployeeRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Username je obavezan.");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Password je obavezan.");
        }
        if (request.getFirstName() == null || request.getFirstName().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Ime radnika je obavezno.");
        }
        if (request.getLastName() == null || request.getLastName().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Prezime radnika je obavezno.");
        }
        if (request.getEmployeeCategory() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Kategorija radnika je obavezna.");
        }

        if (request.getEmployeeCategory() == EmployeeCategory.MEDICAL) {
            if (request.getNonMedicalStaffType() != null) {
                throw new ResponseStatusException(BAD_REQUEST, "Za medicinsko osoblje ne treba slati tip nemedicinskog osoblja.");
            }
            if (request.getMedicalStaffType() == null) {
                throw new ResponseStatusException(BAD_REQUEST, "Tip medicinskog osoblja je obavezan.");
            }
            switch (request.getMedicalStaffType()) {
                case DOCTOR -> {
                    validateMedicalCommon(request);
                    if (request.getSpecialization() == null || request.getSpecialization().isBlank()) {
                        throw new ResponseStatusException(BAD_REQUEST, "Specijalizacija lekara je obavezna.");
                    }
                }
                case MEDICAL_TECHNICIAN -> {
                    validateMedicalCommon(request);
                    if (request.getProfile() == null || request.getProfile().isBlank()) {
                        throw new ResponseStatusException(BAD_REQUEST, "Profil medicinskog tehnicara je obavezan.");
                    }
                }
            }
        } else if (request.getEmployeeCategory() == EmployeeCategory.NON_MEDICAL) {
            if (request.getMedicalStaffType() != null) {
                throw new ResponseStatusException(BAD_REQUEST, "Za nemedicinsko osoblje ne treba slati tip medicinskog osoblja.");
            }
            if (request.getNonMedicalStaffType() == null) {
                throw new ResponseStatusException(BAD_REQUEST, "Tip nemedicinskog osoblja je obavezan.");
            }
        }
    }

    private void validateMedicalCommon(CreateEmployeeRequest request) {
        if (request.getDepartmentId() == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Medicinsko osoblje mora biti rasporedjeno na odeljenje.");
        }
        if (request.getProfessionalTitle() == null || request.getProfessionalTitle().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Strucno zvanje je obavezno.");
        }
        if (request.getEducationLevel() == null || request.getEducationLevel().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Nivo obrazovanja je obavezan.");
        }
    }

    private List<Role> resolveRoles(CreateEmployeeRequest request) {
        List<Role> roles = new ArrayList<>();

        if (request.getEmployeeCategory() == EmployeeCategory.MEDICAL) {
            switch (request.getMedicalStaffType()) {
                case DOCTOR -> {
                    roles.add(findRole("ROLE_USER"));
                    roles.add(findRole("ROLE_DOCTOR"));
                }
                case MEDICAL_TECHNICIAN -> {
                    roles.add(findRole("ROLE_USER"));
                    roles.add(findRole("ROLE_MEDICAL_NURSE"));
                }
            }
        } else {
            switch (request.getNonMedicalStaffType()) {
                case ADMINISTRATIVE_WORKER -> {
                    roles.add(findRole("ROLE_ADMIN"));
                    roles.add(findRole("ROLE_ADMINISTRATIVE_WORKER"));
                }
                case ACCOUNTANT -> {
                    roles.add(findRole("ROLE_USER"));
                    roles.add(findRole("ROLE_ACCOUNTANT"));
                }
                case CLEANING_LADY -> roles.add(findRole("ROLE_USER"));
            }
        }

        return roles;
    }

    private Role findRole(String roleName) {
        return roleRepository.findByName(roleName).stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Rola nije pronadjena: " + roleName));
    }

    private Worker buildWorker(CreateEmployeeRequest request) {
        if (request.getEmployeeCategory() == EmployeeCategory.MEDICAL) {
            return switch (request.getMedicalStaffType()) {
                case DOCTOR -> {
                    Doctor doctor = new Doctor();
                    doctor.setMedicalStaffType(MedicalStaffType.DOCTOR);
                    doctor.setProfessionalTitle(request.getProfessionalTitle());
                    doctor.setEducationLevel(request.getEducationLevel());
                    doctor.setDepartment(findDepartment(request.getDepartmentId()));
                    doctor.setSpecialization(request.getSpecialization());
                    doctor.setSubspecialization(request.getSubspecialization());
                    yield doctor;
                }
                case MEDICAL_TECHNICIAN -> {
                    MedicalTechnician technician = new MedicalTechnician();
                    technician.setMedicalStaffType(MedicalStaffType.MEDICAL_TECHNICIAN);
                    technician.setProfessionalTitle(request.getProfessionalTitle());
                    technician.setEducationLevel(request.getEducationLevel());
                    technician.setDepartment(findDepartment(request.getDepartmentId()));
                    technician.setProfile(request.getProfile());
                    yield technician;
                }
            };
        }

        return switch (request.getNonMedicalStaffType()) {
            case ADMINISTRATIVE_WORKER -> {
                AdministrativeWorker administrativeWorker = new AdministrativeWorker();
                administrativeWorker.setNonMedicalStaffType(NonMedicalStaffType.ADMINISTRATIVE_WORKER);
                yield administrativeWorker;
            }
            case ACCOUNTANT -> {
                Accountant accountant = new Accountant();
                accountant.setNonMedicalStaffType(NonMedicalStaffType.ACCOUNTANT);
                yield accountant;
            }
            case CLEANING_LADY -> throw new ResponseStatusException(BAD_REQUEST, "Kreiranje spremacice trenutno nije podrzano.");
        };
    }

    private Department findDepartment(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Odeljenje nije pronadjeno."));
    }

    private EmployeeResponse mapToResponse(Worker worker) {
        EmployeeResponse response = new EmployeeResponse();
        response.setId(worker.getId());
        response.setFirstName(worker.getFirstName());
        response.setLastName(worker.getLastName());
        response.setEmail(worker.getEmail());

        if (worker.getUser() != null) {
            response.setUsername(worker.getUser().getUsername());
        }

        if (worker.getSupervisor() != null) {
            response.setSupervisorId(worker.getSupervisor().getId());
            response.setSupervisorName(worker.getSupervisor().getFirstName() + " " + worker.getSupervisor().getLastName());
        }

        if (worker instanceof MedicalStaff medicalStaff) {
            response.setEmployeeCategory(EmployeeCategory.MEDICAL);
            response.setMedicalStaffType(medicalStaff.getMedicalStaffType());
            response.setProfessionalTitle(medicalStaff.getProfessionalTitle());
            response.setEducationLevel(medicalStaff.getEducationLevel());
            if (medicalStaff.getDepartment() != null) {
                response.setDepartmentId(medicalStaff.getDepartment().getId());
                response.setDepartmentName(medicalStaff.getDepartment().getName());
            }
        }

        if (worker instanceof NonMedicalStaff nonMedicalStaff) {
            response.setEmployeeCategory(EmployeeCategory.NON_MEDICAL);
            response.setNonMedicalStaffType(nonMedicalStaff.getNonMedicalStaffType());
        }

        if (worker instanceof Doctor doctor) {
            response.setSpecialization(doctor.getSpecialization());
            response.setSubspecialization(doctor.getSubspecialization());
        }

        if (worker instanceof MedicalTechnician medicalTechnician) {
            response.setProfile(medicalTechnician.getProfile());
        }

        return response;
    }

    private boolean matchesCategory(Worker worker, EmployeeCategory employeeCategory) {
        if (employeeCategory == null) {
            return true;
        }
        return employeeCategory == EmployeeCategory.MEDICAL
                ? worker instanceof MedicalStaff
                : worker instanceof NonMedicalStaff;
    }

    private boolean matchesMedicalType(Worker worker, MedicalStaffType medicalStaffType) {
        if (medicalStaffType == null) {
            return true;
        }
        return worker instanceof MedicalStaff medicalStaff
                && medicalStaff.getMedicalStaffType() == medicalStaffType;
    }

    private boolean matchesNonMedicalType(Worker worker, NonMedicalStaffType nonMedicalStaffType) {
        if (nonMedicalStaffType == null) {
            return true;
        }
        return worker instanceof NonMedicalStaff nonMedicalStaff
                && nonMedicalStaff.getNonMedicalStaffType() == nonMedicalStaffType;
    }
}
