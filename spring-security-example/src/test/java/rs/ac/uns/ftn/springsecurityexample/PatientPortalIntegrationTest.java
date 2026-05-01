package rs.ac.uns.ftn.springsecurityexample;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PatientPortalIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldAllowPatientToViewOwnMedicalRecordAndExaminations() throws Exception {
        String patientToken = loginAndExtractToken("petar.petrovic", "123");

        mockMvc.perform(get("/api/patient-portal/medical-record")
                        .header("Authorization", bearer(patientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Petar"));

        mockMvc.perform(get("/api/patient-portal/examinations")
                        .header("Authorization", bearer(patientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].patientName").value("Petar Petrovic"));
    }
}
