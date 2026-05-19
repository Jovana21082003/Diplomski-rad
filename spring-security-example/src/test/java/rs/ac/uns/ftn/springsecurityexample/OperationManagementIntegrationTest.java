package rs.ac.uns.ftn.springsecurityexample;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OperationManagementIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldCreatePendingOperationThenConfirmAdvanceAndFinalizeOperation() throws Exception {
        Long patientId = findPatientIdByJmbg("0101990712345");
        Long hallId = findHallId();
        LocalDateTime start = LocalDateTime.of(2030, 2, 14, 8, 0);

        String createResponse = mockMvc.perform(post("/api/operations")
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "scheduledById": %d,
                                  "patientId": %d,
                                  "roomId": %d,
                                  "scheduledAt": "%s",
                                  "durationMinutes": 120,
                                  "advanceAmount": 25000,
                                  "doctorIds": [%d, %d],
                                  "nurseIds": [%d, %d]
                                }
                                """.formatted(
                                adminWorkerId,
                                patientId,
                                hallId,
                                format(start),
                                doctorWorkerId,
                                anesthesiologistWorkerId,
                                anesthesiaNurseWorkerId,
                                instrumentNurseWorkerId
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_CONFIRMATION"))
                .andExpect(jsonPath("$.advancePaid").value(false))
                .andExpect(jsonPath("$.preoperativeApproved").doesNotExist())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long operationId = objectMapper.readTree(createResponse).get("id").asLong();
        scheduleApprovedPreoperative(operationId, patientId, start.minusDays(2));

        mockMvc.perform(patch("/api/operations/{operationId}/advance-payment", operationId)
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "paid": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.advancePaid").value(true))
                .andExpect(jsonPath("$.readyForConfirmation").value(true));

        mockMvc.perform(post("/api/operations/{operationId}/confirm", operationId)
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.readyForConfirmation").value(true));
    }

    @Test
    void shouldRejectOperationWithoutAnesthesiologistAndInstrumentNurse() throws Exception {
        Long patientId = findPatientIdByJmbg("0101990712345");
        Long hallId = findHallId();
        LocalDateTime start = LocalDateTime.of(2030, 2, 15, 8, 0);

        mockMvc.perform(post("/api/operations")
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "scheduledById": %d,
                                  "patientId": %d,
                                  "roomId": %d,
                                  "scheduledAt": "%s",
                                  "durationMinutes": 90,
                                  "advanceAmount": 20000,
                                  "doctorIds": [%d, %d],
                                  "nurseIds": [%d, %d]
                                }
                                """.formatted(
                                adminWorkerId,
                                patientId,
                                hallId,
                                format(start),
                                doctorWorkerId,
                                createDoctor("dr.treci" + COUNTER.incrementAndGet(), "Treći", "Lekar"),
                                nurseWorkerId,
                                anesthesiaNurseWorkerId
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(result -> assertThat(result.getResolvedException()).isNotNull())
                .andExpect(result -> assertThat(result.getResolvedException().getMessage())
                        .contains("anesteziolog"));
    }

    @Test
    void shouldCancelPendingOperation() throws Exception {
        Long patientId = findPatientIdByJmbg("0101990712345");
        Long hallId = findHallId();
        LocalDateTime start = LocalDateTime.of(2030, 2, 16, 8, 0);

        String createResponse = mockMvc.perform(post("/api/operations")
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "scheduledById": %d,
                                  "patientId": %d,
                                  "roomId": %d,
                                  "scheduledAt": "%s",
                                  "durationMinutes": 120,
                                  "advanceAmount": 30000,
                                  "doctorIds": [%d, %d],
                                  "nurseIds": [%d, %d]
                                }
                                """.formatted(
                                adminWorkerId,
                                patientId,
                                hallId,
                                format(start),
                                doctorWorkerId,
                                anesthesiologistWorkerId,
                                anesthesiaNurseWorkerId,
                                instrumentNurseWorkerId
                        )))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long operationId = objectMapper.readTree(createResponse).get("id").asLong();

        mockMvc.perform(patch("/api/operations/{operationId}/cancel", operationId)
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void shouldKeepOperationPendingWhenNoApprovedPreoperativeReportExists() throws Exception {
        Long patientId = createPatient("Operacija", "BezPreopa");
        Long hallId = findHallId();
        LocalDateTime start = LocalDateTime.of(2030, 2, 17, 8, 0);

        String createResponse = mockMvc.perform(post("/api/operations")
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "scheduledById": %d,
                                  "patientId": %d,
                                  "roomId": %d,
                                  "scheduledAt": "%s",
                                  "durationMinutes": 120,
                                  "advanceAmount": 30000,
                                  "doctorIds": [%d, %d],
                                  "nurseIds": [%d, %d]
                                }
                                """.formatted(
                                adminWorkerId,
                                patientId,
                                hallId,
                                format(start),
                                doctorWorkerId,
                                anesthesiologistWorkerId,
                                anesthesiaNurseWorkerId,
                                instrumentNurseWorkerId
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.preoperativeApproved").doesNotExist())
                .andExpect(jsonPath("$.readyForConfirmation").value(false))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long operationId = objectMapper.readTree(createResponse).get("id").asLong();

        mockMvc.perform(patch("/api/operations/{operationId}/advance-payment", operationId)
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "paid": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.advancePaid").value(true))
                .andExpect(jsonPath("$.readyForConfirmation").value(false));

        mockMvc.perform(post("/api/operations/{operationId}/confirm", operationId)
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(result -> assertThat(result.getResolvedException()).isNotNull())
                .andExpect(result -> assertThat(result.getResolvedException().getMessage())
                        .contains("preoperativni pregled"));
    }

    @Test
    void shouldExposeConfirmedOperationToAssignedDoctorAndPatient() throws Exception {
        Long patientId = findPatientIdByJmbg("0101990712345");
        Long hallId = findHallId();
        LocalDateTime start = LocalDateTime.of(2030, 2, 18, 8, 0);

        String createResponse = mockMvc.perform(post("/api/operations")
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "scheduledById": %d,
                                  "patientId": %d,
                                  "roomId": %d,
                                  "scheduledAt": "%s",
                                  "durationMinutes": 90,
                                  "advanceAmount": 28000,
                                  "doctorIds": [%d, %d],
                                  "nurseIds": [%d, %d]
                                }
                                """.formatted(
                                adminWorkerId,
                                patientId,
                                hallId,
                                format(start),
                                doctorWorkerId,
                                anesthesiologistWorkerId,
                                anesthesiaNurseWorkerId,
                                instrumentNurseWorkerId
                        )))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long operationId = objectMapper.readTree(createResponse).get("id").asLong();
        scheduleApprovedPreoperative(operationId, patientId, start.minusDays(1));

        mockMvc.perform(patch("/api/operations/{operationId}/advance-payment", operationId)
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "paid": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.readyForConfirmation").value(true));

        mockMvc.perform(post("/api/operations/{operationId}/confirm", operationId)
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        mockMvc.perform(get("/api/operations")
                        .header("Authorization", bearer(doctorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$[*].id").value(hasItem(operationId.intValue())));

        mockMvc.perform(get("/api/operations")
                        .header("Authorization", bearer(patientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$[*].id").value(hasItem(operationId.intValue())));
    }
}
