package rs.ac.uns.ftn.springsecurityexample.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import rs.ac.uns.ftn.springsecurityexample.model.AdministrativeWorker;
import rs.ac.uns.ftn.springsecurityexample.model.Accountant;
import rs.ac.uns.ftn.springsecurityexample.model.AsaClassification;
import rs.ac.uns.ftn.springsecurityexample.model.Department;
import rs.ac.uns.ftn.springsecurityexample.model.Doctor;
import rs.ac.uns.ftn.springsecurityexample.model.Examination;
import rs.ac.uns.ftn.springsecurityexample.model.GeneralExamination;
import rs.ac.uns.ftn.springsecurityexample.model.ExaminationStatus;
import rs.ac.uns.ftn.springsecurityexample.model.ExaminationType;
import rs.ac.uns.ftn.springsecurityexample.model.Gender;
import rs.ac.uns.ftn.springsecurityexample.model.MedicalRecord;
import rs.ac.uns.ftn.springsecurityexample.model.MedicalStaffType;
import rs.ac.uns.ftn.springsecurityexample.model.MedicalTechnician;
import rs.ac.uns.ftn.springsecurityexample.model.NonMedicalStaffType;
import rs.ac.uns.ftn.springsecurityexample.model.Operation;
import rs.ac.uns.ftn.springsecurityexample.model.OperationStatus;
import rs.ac.uns.ftn.springsecurityexample.model.Patient;
import rs.ac.uns.ftn.springsecurityexample.model.PreoperativeExamination;
import rs.ac.uns.ftn.springsecurityexample.model.Report;
import rs.ac.uns.ftn.springsecurityexample.model.Role;
import rs.ac.uns.ftn.springsecurityexample.model.Room;
import rs.ac.uns.ftn.springsecurityexample.model.RoomType;
import rs.ac.uns.ftn.springsecurityexample.model.Salary;
import rs.ac.uns.ftn.springsecurityexample.model.SalaryStatus;
import rs.ac.uns.ftn.springsecurityexample.model.User;
import rs.ac.uns.ftn.springsecurityexample.repository.DepartmentRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.ExaminationRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.ExaminationTypeRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.OperationRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.PatientRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.ReportRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.RoleRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.RoomRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.SalaryRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.UserRepository;

import java.sql.Timestamp;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedUsers(
            UserRepository userRepository,
            RoleRepository roleRepository,
            DepartmentRepository departmentRepository,
            RoomRepository roomRepository,
            PatientRepository patientRepository,
            ExaminationTypeRepository examinationTypeRepository,
            ExaminationRepository examinationRepository,
            OperationRepository operationRepository,
            ReportRepository reportRepository,
            SalaryRepository salaryRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            Role roleUser = roleRepository.findByName("ROLE_USER").stream().findFirst().orElseThrow();
            Role roleAdmin = roleRepository.findByName("ROLE_ADMIN").stream().findFirst().orElseThrow();
            Role roleDoctor = roleRepository.findByName("ROLE_DOCTOR").stream().findFirst().orElseThrow();
            Role roleNurse = roleRepository.findByName("ROLE_MEDICAL_NURSE").stream().findFirst().orElseThrow();
            Role roleAdministrativeWorker = roleRepository.findByName("ROLE_ADMINISTRATIVE_WORKER").stream().findFirst().orElseThrow();
            Role roleAccountant = roleRepository.findByName("ROLE_ACCOUNTANT").stream().findFirst().orElseThrow();
            Role rolePatient = roleRepository.findByName("ROLE_PATIENT").stream().findFirst().orElseThrow();

            Department orlDepartment = new Department();
            orlDepartment.setName("ORL");
            orlDepartment.setLocation("Prvi sprat");
            orlDepartment = departmentRepository.save(orlDepartment);

            Room ordination = new Room();
            ordination.setLabel("Ordinacija 1");
            ordination.setRoomType(RoomType.ORDINATION);
            ordination.setDepartment(orlDepartment);
            ordination = roomRepository.save(ordination);

            Room hall = new Room();
            hall.setLabel("Sala 1");
            hall.setRoomType(RoomType.HALL);
            hall.setDepartment(orlDepartment);
            roomRepository.save(hall);

            Room patientRoom = new Room();
            patientRoom.setLabel("Soba 101");
            patientRoom.setRoomType(RoomType.ROOM);
            patientRoom.setDepartment(orlDepartment);
            roomRepository.save(patientRoom);

            AdministrativeWorker administrativeWorker = new AdministrativeWorker();
            administrativeWorker.setFirstName("Ana");
            administrativeWorker.setLastName("Admin");
            administrativeWorker.setEmail("ana.admin@orl.rs");
            administrativeWorker.setNonMedicalStaffType(NonMedicalStaffType.ADMINISTRATIVE_WORKER);

            User administrativeUser = createUser(
                    "admin.radnik",
                    "123",
                    List.of(roleAdmin, roleAdministrativeWorker),
                    passwordEncoder
            );
            administrativeUser.setWorker(administrativeWorker);
            administrativeWorker.setUser(administrativeUser);
            administrativeUser = userRepository.save(administrativeUser);
            administrativeWorker = (AdministrativeWorker) administrativeUser.getWorker();

            Doctor doctor = new Doctor();
            doctor.setFirstName("Milan");
            doctor.setLastName("Jovanovic");
            doctor.setEmail("milan.jovanovic@orl.rs");
            doctor.setProfessionalTitle("Specijalista ORL");
            doctor.setEducationLevel("Medicinski fakultet");
            doctor.setMedicalStaffType(MedicalStaffType.DOCTOR);
            doctor.setDepartment(orlDepartment);
            doctor.setSpecialization("Otorinolaringologija");
            doctor.setSubspecialization("Rinologija");
            doctor.setSupervisor(administrativeWorker);

            User doctorUser = createUser(
                    "dr.jovanovic",
                    "123",
                    List.of(roleUser, roleDoctor),
                    passwordEncoder
            );
            doctorUser.setWorker(doctor);
            doctor.setUser(doctorUser);
            doctorUser = userRepository.save(doctorUser);
            doctor = (Doctor) doctorUser.getWorker();

            Doctor anesthesiologist = new Doctor();
            anesthesiologist.setFirstName("Nikola");
            anesthesiologist.setLastName("Anic");
            anesthesiologist.setEmail("nikola.anic@orl.rs");
            anesthesiologist.setProfessionalTitle("Specijalista anesteziologije");
            anesthesiologist.setEducationLevel("Medicinski fakultet");
            anesthesiologist.setMedicalStaffType(MedicalStaffType.DOCTOR);
            anesthesiologist.setDepartment(orlDepartment);
            anesthesiologist.setSpecialization("Anesteziologija");
            anesthesiologist.setSubspecialization("Opšta anestezija");
            anesthesiologist.setSupervisor(administrativeWorker);

            User anesthesiologistUser = createUser(
                    "dr.anic",
                    "123",
                    List.of(roleUser, roleDoctor),
                    passwordEncoder
            );
            anesthesiologistUser.setWorker(anesthesiologist);
            anesthesiologist.setUser(anesthesiologistUser);
            anesthesiologistUser = userRepository.save(anesthesiologistUser);
            anesthesiologist = (Doctor) anesthesiologistUser.getWorker();

            MedicalTechnician nurse = new MedicalTechnician();
            nurse.setFirstName("Ivana");
            nurse.setLastName("Ivic");
            nurse.setEmail("ivana.ivic@orl.rs");
            nurse.setProfessionalTitle("Medicinska sestra");
            nurse.setEducationLevel("Srednja medicinska skola");
            nurse.setMedicalStaffType(MedicalStaffType.MEDICAL_TECHNICIAN);
            nurse.setDepartment(orlDepartment);
            nurse.setProfile("Opsti smer");
            nurse.setSupervisor(doctor);

            User nurseUser = createUser(
                    "sestra.ivana",
                    "123",
                    List.of(roleUser, roleNurse),
                    passwordEncoder
            );
            nurseUser.setWorker(nurse);
            nurse.setUser(nurseUser);
            nurseUser = userRepository.save(nurseUser);
            nurse = (MedicalTechnician) nurseUser.getWorker();

            MedicalTechnician anesthesiaNurse = new MedicalTechnician();
            anesthesiaNurse.setFirstName("Jelena");
            anesthesiaNurse.setLastName("Jelic");
            anesthesiaNurse.setEmail("jelena.jelic@orl.rs");
            anesthesiaNurse.setProfessionalTitle("Medicinska sestra");
            anesthesiaNurse.setEducationLevel("Srednja medicinska škola");
            anesthesiaNurse.setMedicalStaffType(MedicalStaffType.MEDICAL_TECHNICIAN);
            anesthesiaNurse.setDepartment(orlDepartment);
            anesthesiaNurse.setProfile("Anesteticar");
            anesthesiaNurse.setSupervisor(doctor);

            User anesthesiaNurseUser = createUser(
                    "sestra.jelena",
                    "123",
                    List.of(roleUser, roleNurse),
                    passwordEncoder
            );
            anesthesiaNurseUser.setWorker(anesthesiaNurse);
            anesthesiaNurse.setUser(anesthesiaNurseUser);
            anesthesiaNurseUser = userRepository.save(anesthesiaNurseUser);

            MedicalTechnician instrumentNurse = new MedicalTechnician();
            instrumentNurse.setFirstName("Sofija");
            instrumentNurse.setLastName("Savic");
            instrumentNurse.setEmail("sofija.savic@orl.rs");
            instrumentNurse.setProfessionalTitle("Medicinska sestra");
            instrumentNurse.setEducationLevel("Srednja medicinska škola");
            instrumentNurse.setMedicalStaffType(MedicalStaffType.MEDICAL_TECHNICIAN);
            instrumentNurse.setDepartment(orlDepartment);
            instrumentNurse.setProfile("Instrumentarka");
            instrumentNurse.setSupervisor(doctor);

            User instrumentNurseUser = createUser(
                    "sestra.sofija",
                    "123",
                    List.of(roleUser, roleNurse),
                    passwordEncoder
            );
            instrumentNurseUser.setWorker(instrumentNurse);
            instrumentNurse.setUser(instrumentNurseUser);
            userRepository.save(instrumentNurseUser);

            Accountant accountant = new Accountant();
            accountant.setFirstName("Rada");
            accountant.setLastName("Racun");
            accountant.setEmail("rada.racun@orl.rs");
            accountant.setNonMedicalStaffType(NonMedicalStaffType.ACCOUNTANT);
            accountant.setSupervisor(administrativeWorker);

            User accountantUser = createUser(
                    "racunovodja.rada",
                    "123",
                    List.of(roleUser, roleAccountant),
                    passwordEncoder
            );
            accountantUser.setWorker(accountant);
            accountant.setUser(accountantUser);
            accountantUser = userRepository.save(accountantUser);
            accountant = (Accountant) accountantUser.getWorker();

            Patient patientForCancellation = findOrCreatePatient(
                    patientRepository,
                    "1206990712345",
                    "Petar",
                    "Petrovic",
                    "petar.petrovic@example.com",
                    "+38160111222",
                    Gender.MALE
            );
            Patient patientForReport = findOrCreatePatient(
                    patientRepository,
                    "0101990712345",
                    "Marija",
                    "Markovic",
                    "marija.markovic@example.com",
                    "+381601234567",
                    Gender.FEMALE
            );
            attachPatientUser(patientForCancellation, "petar.petrovic", "123", List.of(rolePatient), passwordEncoder, userRepository, patientRepository);
            attachPatientUser(patientForReport, "marija.markovic", "123", List.of(rolePatient), passwordEncoder, userRepository, patientRepository);
            ExaminationType controlExaminationType = findOrCreateExaminationType(
                    examinationTypeRepository,
                    "ORL kontrolni pregled",
                    "Standardni kontrolni pregled ORL pacijenta",
                    30
            );

            GeneralExamination scheduledExamination = new GeneralExamination();
            scheduledExamination.setExaminationKind(rs.ac.uns.ftn.springsecurityexample.model.ExaminationKind.GENERAL);
            scheduledExamination.setScheduledBy(administrativeWorker);
            scheduledExamination.setDoctor(doctor);
            scheduledExamination.setNurse(nurse);
            scheduledExamination.setPatient(patientForCancellation);
            scheduledExamination.setExaminationType(controlExaminationType);
            scheduledExamination.setRoom(ordination);
            scheduledExamination.setScheduledAt(LocalDateTime.of(2026, 5, 5, 10, 0));
            scheduledExamination.setPlannedEndAt(scheduledExamination.getScheduledAt().plusMinutes(controlExaminationType.getDurationMinutes()));
            scheduledExamination.setStatus(ExaminationStatus.SCHEDULED);
            examinationRepository.save(scheduledExamination);

            PreoperativeExamination completedExamination = new PreoperativeExamination();
            completedExamination.setExaminationKind(rs.ac.uns.ftn.springsecurityexample.model.ExaminationKind.PREOPERATIVE);
            completedExamination.setScheduledBy(administrativeWorker);
            completedExamination.setDoctor(anesthesiologist);
            completedExamination.setNurse(anesthesiaNurse);
            completedExamination.setPatient(patientForReport);
            completedExamination.setRoom(ordination);
            completedExamination.setScheduledAt(LocalDateTime.of(2026, 4, 28, 9, 30));
            completedExamination.setPlannedEndAt(completedExamination.getScheduledAt().plusMinutes(45));
            completedExamination.setPerformedAt(LocalDateTime.of(2026, 4, 28, 10, 0));
            completedExamination.setOperationMessage("Pacijent pripremljen za planiranu operaciju sinusa.");
            completedExamination.setAsaClassification(AsaClassification.ASA_II);
            completedExamination.setStatus(ExaminationStatus.COMPLETED);
            examinationRepository.save(completedExamination);

            Report completedPreoperativeReport = new Report();
            completedPreoperativeReport.setDoctor(anesthesiologist);
            completedPreoperativeReport.setFindingText("Preoperativni pregled završen. Pacijent je odobren za planiranu operaciju.");
            completedPreoperativeReport.setCreatedAt(LocalDateTime.of(2026, 4, 28, 10, 0));
            completedPreoperativeReport.setApprovedForOperation(true);
            completedPreoperativeReport.setMedicalRecord(patientForReport.getMedicalRecord());
            completedPreoperativeReport.setExamination(completedExamination);
            reportRepository.save(completedPreoperativeReport);
            patientForReport.getMedicalRecord().getReports().add(completedPreoperativeReport);

            Operation scheduledOperation = new Operation();
            scheduledOperation.setPatient(patientForReport);
            scheduledOperation.setScheduledBy(administrativeWorker);
            scheduledOperation.setRoom(hall);
            scheduledOperation.setPreoperativeExamination(completedExamination);
            scheduledOperation.setDoctors(List.of(doctor, anesthesiologist));
            scheduledOperation.setNurses(List.of(anesthesiaNurse, instrumentNurse));
            scheduledOperation.setScheduledAt(LocalDateTime.of(2026, 5, 22, 8, 30));
            scheduledOperation.setPlannedEndAt(LocalDateTime.of(2026, 5, 22, 10, 30));
            scheduledOperation.setDurationMinutes(120);
            scheduledOperation.setAdvanceAmount(new BigDecimal("45000.00"));
            scheduledOperation.setAdvancePaid(true);
            scheduledOperation.setAdvancePaidAt(LocalDateTime.of(2026, 5, 15, 11, 0));
            scheduledOperation.setStatus(OperationStatus.CONFIRMED);
            scheduledOperation = operationRepository.save(scheduledOperation);
            completedExamination.setOperation(scheduledOperation);
            examinationRepository.save(completedExamination);

            Salary doctorSalary = new Salary();
            doctorSalary.setWorker(doctor);
            doctorSalary.setAccountant(accountant);
            doctorSalary.setAmount(new BigDecimal("145000.00"));
            doctorSalary.setIssuedAt(LocalDate.of(2026, 5, 1));
            doctorSalary.setSalaryStatus(SalaryStatus.CALCULATED);
            salaryRepository.save(doctorSalary);
        };
    }

    private User createUser(
            String username,
            String rawPassword,
            List<Role> roles,
            PasswordEncoder passwordEncoder
    ) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setEnabled(true);
        user.setLastPasswordResetDate(new Timestamp(new Date().getTime()));
        user.setRoles(new ArrayList<>(roles));
        return user;
    }

    private void attachPatientUser(
            Patient patient,
            String username,
            String password,
            List<Role> roles,
            PasswordEncoder passwordEncoder,
            UserRepository userRepository,
            PatientRepository patientRepository
    ) {
        User patientUser = createUser(username, password, roles, passwordEncoder);
        patientUser = userRepository.save(patientUser);
        patientUser.setPatient(patient);
        patient.setUser(patientUser);
        patientRepository.save(patient);
    }

    private Patient findOrCreatePatient(
            PatientRepository patientRepository,
            String jmbg,
            String firstName,
            String lastName,
            String email,
            String phone,
            Gender gender
    ) {
        return patientRepository.findByJmbg(jmbg).orElseGet(() -> {
            Patient patient = new Patient();
            patient.setJmbg(jmbg);
            patient.setFirstName(firstName);
            patient.setLastName(lastName);
            patient.setEmail(email);
            patient.setPhone(phone);
            patient.setGender(gender);

            MedicalRecord medicalRecord = new MedicalRecord();
            medicalRecord.setPatient(patient);
            medicalRecord.setCreatedAt(LocalDateTime.now());
            patient.setMedicalRecord(medicalRecord);

            return patientRepository.save(patient);
        });
    }

    private ExaminationType findOrCreateExaminationType(
            ExaminationTypeRepository examinationTypeRepository,
            String name,
            String description,
            Integer durationMinutes
    ) {
        return examinationTypeRepository.findByName(name).orElseGet(() -> {
            ExaminationType examinationType = new ExaminationType();
            examinationType.setName(name);
            examinationType.setDescription(description);
            examinationType.setDurationMinutes(durationMinutes);
            return examinationTypeRepository.save(examinationType);
        });
    }
}
