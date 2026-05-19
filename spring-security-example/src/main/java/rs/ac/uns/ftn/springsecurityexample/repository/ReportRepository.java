package rs.ac.uns.ftn.springsecurityexample.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.springsecurityexample.model.Report;

import java.util.Optional;

public interface ReportRepository extends JpaRepository<Report, Long> {
    boolean existsByExaminationId(Long examinationId);
    Optional<Report> findByExaminationId(Long examinationId);
    boolean existsByOperationId(Long operationId);
    Optional<Report> findByOperationId(Long operationId);
}
