package rs.ac.uns.ftn.springsecurityexample.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.springsecurityexample.model.Examination;
import rs.ac.uns.ftn.springsecurityexample.model.ExaminationStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface ExaminationRepository extends JpaRepository<Examination, Long> {
    List<Examination> findAllByDoctorIdAndStatus(Long doctorId, ExaminationStatus status);
    List<Examination> findAllByNurseIdAndStatus(Long nurseId, ExaminationStatus status);
    List<Examination> findAllByPatientIdAndStatus(Long patientId, ExaminationStatus status);
    List<Examination> findAllByRoomIdAndStatus(Long roomId, ExaminationStatus status);
    List<Examination> findAllByPatientId(Long patientId);
}
