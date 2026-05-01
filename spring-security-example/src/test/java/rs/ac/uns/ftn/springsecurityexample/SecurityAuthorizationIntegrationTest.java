package rs.ac.uns.ftn.springsecurityexample;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SecurityAuthorizationIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldForbidDoctorFromCreatingPatient() throws Exception {
        mockMvc.perform(post("/api/patients")
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(doctorToken))
                        .content("""
                                {
                                  "jmbg": "%s",
                                  "firstName": "Forbidden",
                                  "lastName": "Doctor",
                                  "email": "forbidden.doctor@example.com",
                                  "phone": "+38160111111",
                                  "gender": "FEMALE"
                                }
                                """.formatted(uniqueJmbg())))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAdminToViewPatientWithoutReports() throws Exception {
        Long patientId = createPatient("Vidljivost", "Karton");

        mockMvc.perform(get("/api/patients/{patientId}", patientId)
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reports", hasSize(0)));
    }

    @Test
    void shouldAllowNurseToViewPatientsWithoutReports() throws Exception {
        Long patientId = createPatient("Sestra", "Pregled");

        mockMvc.perform(get("/api/patients/{patientId}", patientId)
                        .header("Authorization", bearer(nurseToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reports", hasSize(0)));
    }

    @Test
    void shouldReturnCurrentUserProfileAfterLogin() throws Exception {
        mockMvc.perform(get("/api/whoami")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin.radnik"))
                .andExpect(jsonPath("$.worker.firstName").value("Ana"))
                .andExpect(jsonPath("$.roles", hasSize(2)));
    }

    @Test
    void shouldForbidDoctorFromCalculatingSalary() throws Exception {
        mockMvc.perform(post("/api/salaries")
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(doctorToken))
                        .content("""
                                {
                                  "workerId": %d,
                                  "accountantId": %d,
                                  "amount": 155000.00,
                                  "issuedAt": "2030-02-01",
                                  "salaryStatus": "CALCULATED"
                                }
                                """.formatted(doctorWorkerId, accountantWorkerId)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldForbidDoctorFromSchedulingExamination() throws Exception {
        Long patientId = createPatient("Zabrana", "Zakazivanje");
        Long typeId = createExaminationType("Forbidden scheduling " + COUNTER.incrementAndGet(), 20);

        mockMvc.perform(post("/api/examinations")
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(doctorToken))
                        .content("""
                                {
                                  "scheduledById": %d,
                                  "patientId": %d,
                                  "doctorId": %d,
                                  "examinationKind": "GENERAL",
                                  "examinationTypeId": %d,
                                  "roomId": 1,
                                  "scheduledAt": "2030-01-15T10:00:00"
                                }
                                """.formatted(adminWorkerId, patientId, doctorWorkerId, typeId)))
                .andExpect(status().isForbidden());
    }
}
