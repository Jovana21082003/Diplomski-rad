package rs.ac.uns.ftn.springsecurityexample;

import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PatientIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldLoginAndCreatePatientWithMedicalRecord() throws Exception {
        String jmbg = uniqueJmbg();

        mockMvc.perform(post("/api/patients")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "jmbg": "%s",
                                  "firstName": "Test",
                                  "lastName": "Pacijent",
                                  "email": "test.pacijent@example.com",
                                  "phone": "+38160111111",
                                  "gender": "FEMALE"
                                }
                                """.formatted(jmbg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.jmbg").value(jmbg))
                .andExpect(jsonPath("$.medicalRecordId").isNumber());
    }
}
