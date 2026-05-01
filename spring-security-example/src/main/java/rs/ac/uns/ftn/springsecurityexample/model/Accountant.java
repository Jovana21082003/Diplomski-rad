package rs.ac.uns.ftn.springsecurityexample.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "ACCOUNTANTS")
public class Accountant extends NonMedicalStaff {
}
