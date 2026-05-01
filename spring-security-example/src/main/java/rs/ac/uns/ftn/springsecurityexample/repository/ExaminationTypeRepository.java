package rs.ac.uns.ftn.springsecurityexample.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.springsecurityexample.model.ExaminationType;

import java.util.Optional;

public interface ExaminationTypeRepository extends JpaRepository<ExaminationType, Long> {
    Optional<ExaminationType> findByName(String name);
}
