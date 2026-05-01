package rs.ac.uns.ftn.springsecurityexample.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.springsecurityexample.model.Report;

public interface ReportRepository extends JpaRepository<Report, Long> {
    boolean existsByExaminationId(Long examinationId);
}
