package rs.ac.uns.ftn.springsecurityexample;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SalaryIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldCreateSalaryCalculatedByAccountant() throws Exception {
        Long patientId = createPatient("Plata", "RadnikPacijent");
        assertThat(patientId).isNotNull();

        mockMvc.perform(post("/api/salaries")
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(accountantToken))
                        .content("""
                                {
                                  "workerId": %d,
                                  "accountantId": %d,
                                  "amount": 155000.00,
                                  "issuedAt": "2030-02-01",
                                  "salaryStatus": "CALCULATED"
                                }
                                """.formatted(doctorWorkerId, accountantWorkerId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.workerId").value(doctorWorkerId))
                .andExpect(jsonPath("$.accountantId").value(accountantWorkerId))
                .andExpect(jsonPath("$.salaryStatus").value("CALCULATED"));

        mockMvc.perform(get("/api/salaries")
                        .header("Authorization", bearer(accountantToken))
                        .param("workerId", doctorWorkerId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].workerId").value(doctorWorkerId));
    }
}
