package rs.ac.uns.ftn.springsecurityexample;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ExaminationWorkflowIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldCompleteExaminationAndCreateDoctorReport() throws Exception {
        Long patientId = createPatient("Izvestaj", "Pacijent");
        Long typeId = createExaminationType("Izvestaj type " + COUNTER.incrementAndGet(), 30);
        LocalDateTime start = LocalDateTime.of(2030, 1, 12, 11, 0);
        Long examinationId = scheduleGeneral(patientId, doctorWorkerId, typeId, start);

        mockMvc.perform(patch("/api/examinations/{examinationId}/complete", examinationId)
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(doctorToken))
                        .content("""
                                {
                                  "performedAt": "%s"
                                }
                                """.formatted(format(start.plusMinutes(30)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(post("/api/examinations/{examinationId}/report", examinationId)
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(doctorToken))
                        .content("""
                                {
                                  "doctorId": %d,
                                  "findingText": "Pregled uspesno zavrsen i evidentiran."
                                }
                                """.formatted(doctorWorkerId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reports[0].findingText").value("Pregled uspesno zavrsen i evidentiran."));

        mockMvc.perform(get("/api/patients/{patientId}", patientId)
                        .header("Authorization", bearer(doctorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reports[0].doctorId").value(doctorWorkerId));
    }
}
