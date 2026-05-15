package rs.ac.uns.ftn.springsecurityexample;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ExaminationSchedulingIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldCreateExaminationTypeWithDurationAndScheduleGeneralExamination() throws Exception {
        Long patientId = createPatient("Opsti", "Pacijent");
        Long typeId = createExaminationType("Kontrola " + COUNTER.incrementAndGet(), 25);
        LocalDateTime start = LocalDateTime.of(2030, 1, 10, 10, 0);

        mockMvc.perform(post("/api/examinations")
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "scheduledById": %d,
                                  "patientId": %d,
                                  "doctorId": %d,
                                  "nurseId": %d,
                                  "examinationKind": "GENERAL",
                                  "examinationTypeId": %d,
                                  "roomId": 1,
                                  "scheduledAt": "%s"
                                }
                                """.formatted(adminWorkerId, patientId, doctorWorkerId, nurseWorkerId, typeId, format(start))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.examinationKind").value("GENERAL"))
                .andExpect(jsonPath("$.examinationTypeId").value(typeId))
                .andExpect(jsonPath("$.plannedEndAt[0]").value(start.plusMinutes(25).getYear()))
                .andExpect(jsonPath("$.plannedEndAt[1]").value(start.plusMinutes(25).getMonthValue()))
                .andExpect(jsonPath("$.plannedEndAt[2]").value(start.plusMinutes(25).getDayOfMonth()))
                .andExpect(jsonPath("$.plannedEndAt[3]").value(start.plusMinutes(25).getHour()))
                .andExpect(jsonPath("$.plannedEndAt[4]").value(start.plusMinutes(25).getMinute()));
    }

    @Test
    void shouldSchedulePreoperativeExaminationAndCalculatePlannedEndAt() throws Exception {
        Long patientId = createPatient("Preop", "Pacijent");
        Long hallId = findHallId();
        LocalDateTime operationStart = LocalDateTime.of(2030, 1, 14, 9, 0);
        LocalDateTime start = LocalDateTime.of(2030, 1, 10, 12, 0);

        String operationResponse = mockMvc.perform(post("/api/operations")
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "scheduledById": %d,
                                  "patientId": %d,
                                  "roomId": %d,
                                  "scheduledAt": "%s",
                                  "durationMinutes": 120,
                                  "advanceAmount": 18000,
                                  "doctorIds": [%d, %d],
                                  "nurseIds": [%d, %d]
                                }
                                """.formatted(
                                adminWorkerId,
                                patientId,
                                hallId,
                                format(operationStart),
                                doctorWorkerId,
                                anesthesiologistWorkerId,
                                anesthesiaNurseWorkerId,
                                instrumentNurseWorkerId
                        )))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long operationId = objectMapper.readTree(operationResponse).get("id").asLong();

        mockMvc.perform(post("/api/examinations")
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "scheduledById": %d,
                                  "patientId": %d,
                                  "doctorId": %d,
                                  "nurseId": %d,
                                  "examinationKind": "PREOPERATIVE",
                                  "durationMinutes": 45,
                                  "operationId": %d,
                                  "operationMessage": "Pacijent pripremljen za operaciju.",
                                  "asaClassification": "ASA_II",
                                  "roomId": 1,
                                  "scheduledAt": "%s"
                                }
                                """.formatted(
                                adminWorkerId,
                                patientId,
                                anesthesiologistWorkerId,
                                anesthesiaNurseWorkerId,
                                operationId,
                                format(start)
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.examinationKind").value("PREOPERATIVE"))
                .andExpect(jsonPath("$.operationId").value(operationId))
                .andExpect(jsonPath("$.operationMessage").value("Pacijent pripremljen za operaciju."))
                .andExpect(jsonPath("$.asaClassification").value("ASA_II"))
                .andExpect(jsonPath("$.plannedEndAt[0]").value(start.plusMinutes(45).getYear()))
                .andExpect(jsonPath("$.plannedEndAt[1]").value(start.plusMinutes(45).getMonthValue()))
                .andExpect(jsonPath("$.plannedEndAt[2]").value(start.plusMinutes(45).getDayOfMonth()))
                .andExpect(jsonPath("$.plannedEndAt[3]").value(start.plusMinutes(45).getHour()))
                .andExpect(jsonPath("$.plannedEndAt[4]").value(start.plusMinutes(45).getMinute()));
    }

    @Test
    void shouldRejectOverlappingExaminationForDoctor() throws Exception {
        Long firstPatientId = createPatient("Doktor", "Prvi");
        Long secondPatientId = createPatient("Doktor", "Drugi");
        Long typeId = createExaminationType("Doktor overlap " + COUNTER.incrementAndGet(), 30);
        LocalDateTime start = LocalDateTime.of(2030, 1, 11, 10, 0);

        scheduleGeneral(firstPatientId, doctorWorkerId, typeId, start);

        mockMvc.perform(post("/api/examinations")
                        .contentType(APPLICATION_JSON)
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
                                """.formatted(adminWorkerId, secondPatientId, doctorWorkerId, typeId, format(start.plusMinutes(15)))))
                .andExpect(status().isBadRequest())
                .andExpect(result -> assertThat(result.getResolvedException()).isNotNull())
                .andExpect(result -> assertThat(result.getResolvedException().getMessage())
                        .contains("Lekar vec ima drugi zakazan pregled u tom vremenskom intervalu."));
    }

    @Test
    void shouldRejectOverlappingExaminationForPatient() throws Exception {
        Long patientId = createPatient("Pacijent", "Overlap");
        Long firstTypeId = createExaminationType("Pacijent overlap 1 " + COUNTER.incrementAndGet(), 30);
        Long secondTypeId = createExaminationType("Pacijent overlap 2 " + COUNTER.incrementAndGet(), 20);
        Long secondDoctorId = createDoctor("dr.drugi" + COUNTER.incrementAndGet(), "Drugi", "Lekar");
        LocalDateTime start = LocalDateTime.of(2030, 1, 11, 13, 0);

        scheduleGeneral(patientId, doctorWorkerId, firstTypeId, start);

        mockMvc.perform(post("/api/examinations")
                        .contentType(APPLICATION_JSON)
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
                                """.formatted(adminWorkerId, patientId, secondDoctorId, secondTypeId, format(start.plusMinutes(10)))))
                .andExpect(status().isBadRequest())
                .andExpect(result -> assertThat(result.getResolvedException()).isNotNull())
                .andExpect(result -> assertThat(result.getResolvedException().getMessage())
                        .contains("Pacijent vec ima drugi zakazan pregled u tom vremenskom intervalu."));
    }

    @Test
    void shouldAllowRescheduleAfterCancellation() throws Exception {
        Long patientId = createPatient("Cancel", "Pacijent");
        Long typeId = createExaminationType("Cancel type " + COUNTER.incrementAndGet(), 30);
        LocalDateTime start = LocalDateTime.of(2030, 1, 12, 9, 0);
        Long examinationId = scheduleGeneral(patientId, doctorWorkerId, typeId, start);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/examinations/{examinationId}/cancel", examinationId)
                        .contentType(APPLICATION_JSON)
                        .header("Authorization", bearer(adminToken))
                        .content("""
                                {
                                  "cancelledAt": "%s"
                                }
                                """.formatted(format(start.minusHours(1)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(post("/api/examinations")
                        .contentType(APPLICATION_JSON)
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
                                """.formatted(adminWorkerId, patientId, doctorWorkerId, typeId, format(start))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SCHEDULED"));
    }
}
