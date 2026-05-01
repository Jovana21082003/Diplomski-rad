package rs.ac.uns.ftn.springsecurityexample.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "ADMINISTRATIVE_WORKERS")
public class AdministrativeWorker extends NonMedicalStaff {

}
