package rs.ac.uns.ftn.springsecurityexample.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "WORKERS")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Worker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "email")
    private String email;

    @JsonIgnoreProperties({"supervisor", "subordinates", "user"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supervisor_id")
    private Worker supervisor;

    @JsonIgnore
    @OneToMany(mappedBy = "supervisor")
    private List<Worker> subordinates = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "worker")
    private List<Salary> salaries = new ArrayList<>();

    @JsonIgnoreProperties({"password", "roles", "authorities", "worker", "accountNonExpired", "accountNonLocked", "credentialsNonExpired"})
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Worker getSupervisor() {
        return supervisor;
    }

    public void setSupervisor(Worker supervisor) {
        this.supervisor = supervisor;
    }

    public List<Worker> getSubordinates() {
        return subordinates;
    }

    public void setSubordinates(List<Worker> subordinates) {
        this.subordinates = subordinates;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<Salary> getSalaries() {
        return salaries;
    }

    public void setSalaries(List<Salary> salaries) {
        this.salaries = salaries;
    }
}
