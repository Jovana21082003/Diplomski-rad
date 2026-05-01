package rs.ac.uns.ftn.springsecurityexample;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import rs.ac.uns.ftn.springsecurityexample.model.Patient;
import rs.ac.uns.ftn.springsecurityexample.model.Worker;
import rs.ac.uns.ftn.springsecurityexample.repository.ExaminationTypeRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.PatientRepository;
import rs.ac.uns.ftn.springsecurityexample.repository.WorkerRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class BaseIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected WorkerRepository workerRepository;

    @Autowired
    protected PatientRepository patientRepository;

    @Autowired
    protected ExaminationTypeRepository examinationTypeRepository;

    protected String adminToken;
    protected String doctorToken;
    protected String nurseToken;
    protected String accountantToken;
    protected Long adminWorkerId;
    protected Long doctorWorkerId;
    protected Long nurseWorkerId;
    protected Long accountantWorkerId;

    protected static final AtomicInteger COUNTER = new AtomicInteger(1000);
    protected static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @BeforeEach
    void setUpBase() throws Exception {
        adminToken = loginAndExtractToken("admin.radnik", "123");
        doctorToken = loginAndExtractToken("dr.jovanovic", "123");
        nurseToken = loginAndExtractToken("sestra.ivana", "123");
        accountantToken = loginAndExtractToken("racunovodja.rada", "123");
        adminWorkerId = findWorkerId("admin.radnik");
        doctorWorkerId = findWorkerId("dr.jovanovic");
        nurseWorkerId = findWorkerId("sestra.ivana");
        accountantWorkerId = findWorkerId("racunovodja.rada");
    }

    protected String loginAndExtractToken(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "%s"
                                }
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
    }

    protected Long createPatient(String firstNamePrefix, String lastNamePrefix) throws Exception {
        String jmbg = uniqueJmbg();
        String firstName = firstNamePrefix + COUNTER.incrementAndGet();
        String lastName = lastNamePrefix + COUNTER.incrementAndGet();

        MvcResult result = mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "jmbg": "%s",
                                  "firstName": "%s",
                                  "lastName": "%s",
                                  "email": "%s.%s@example.com",
                                  "phone": "+381601234567",
                                  "gender": "MALE"
                                }
                                """.formatted(jmbg, firstName, lastName, firstName.toLowerCase(), lastName.toLowerCase())))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        Patient patient = patientRepository.findByJmbg(jmbg).orElseThrow();
        assertThat(body.get("medicalRecordId").asLong()).isEqualTo(patient.getMedicalRecord().getId());
        return body.get("id").asLong();
    }

    protected Long createExaminationType(String name, int durationMinutes) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/examination-types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "name": "%s",
                                  "description": "Test vrsta pregleda",
                                  "durationMinutes": %d
                                }
                                """.formatted(name, durationMinutes)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(examinationTypeRepository.findByName(name)).isPresent();
        return body.get("id").asLong();
    }

    protected Long scheduleGeneral(Long patientId, Long doctorId, Long examinationTypeId, LocalDateTime start) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/examinations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "scheduledById": %d,
                                  "patientId": %d,
                                  "doctorId": %d,
                                  "examinationKind": "GENERAL",
                                  "examinationTypeId": %d,
                                  "roomId": 1,
                                  "scheduledAt": "%s"
                                }
                                """.formatted(adminWorkerId, patientId, doctorId, examinationTypeId, format(start))))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    protected Long createDoctor(String username, String firstName, String lastName) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "123",
                                  "firstName": "%s",
                                  "lastName": "%s",
                                  "email": "%s.%s@example.com",
                                  "employeeCategory": "MEDICAL",
                                  "medicalStaffType": "DOCTOR",
                                  "professionalTitle": "Specijalista ORL",
                                  "educationLevel": "Medicinski fakultet",
                                  "departmentId": 1,
                                  "specialization": "Otorinolaringologija",
                                  "subspecialization": "Otologija",
                                  "supervisorId": %d
                                }
                                """.formatted(username, firstName, lastName, firstName.toLowerCase(), lastName.toLowerCase(), adminWorkerId)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    protected Long findWorkerId(String username) {
        Worker worker = workerRepository.findByUserUsername(username).orElseThrow();
        return worker.getId();
    }

    protected String uniqueJmbg() {
        return String.format("1001000%06d", COUNTER.incrementAndGet());
    }

    protected String format(LocalDateTime value) {
        return value.format(DATE_TIME_FORMATTER);
    }

    protected String bearer(String token) {
        return "Bearer " + token;
    }
}
