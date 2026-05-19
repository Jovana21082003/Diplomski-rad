package rs.ac.uns.ftn.springsecurityexample.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.springsecurityexample.model.Operation;
import rs.ac.uns.ftn.springsecurityexample.model.OperationStatus;

import java.util.List;

public interface OperationRepository extends JpaRepository<Operation, Long> {
    List<Operation> findAllByStatusIn(List<OperationStatus> statuses);
}
