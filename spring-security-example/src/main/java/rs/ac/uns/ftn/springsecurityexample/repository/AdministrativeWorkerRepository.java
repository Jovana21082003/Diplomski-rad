package rs.ac.uns.ftn.springsecurityexample.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.springsecurityexample.model.AdministrativeWorker;

public interface AdministrativeWorkerRepository extends JpaRepository<AdministrativeWorker, Long> {
}
