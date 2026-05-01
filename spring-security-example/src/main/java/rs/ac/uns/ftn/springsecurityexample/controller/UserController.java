package rs.ac.uns.ftn.springsecurityexample.controller;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import rs.ac.uns.ftn.springsecurityexample.dto.CurrentUserResponse;
import rs.ac.uns.ftn.springsecurityexample.model.MedicalStaff;
import rs.ac.uns.ftn.springsecurityexample.model.NonMedicalStaff;
import rs.ac.uns.ftn.springsecurityexample.model.Patient;
import rs.ac.uns.ftn.springsecurityexample.model.Role;
import rs.ac.uns.ftn.springsecurityexample.model.User;
import rs.ac.uns.ftn.springsecurityexample.model.Worker;
import rs.ac.uns.ftn.springsecurityexample.service.UserService;


// Primer kontrolera cijim metodama mogu pristupiti samo autorizovani korisnici
@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin
public class UserController {


	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private UserService userService;

	// Za pristup ovoj metodi neophodno je da ulogovani korisnik ima ADMIN ulogu
	// Ukoliko nema, server ce vratiti gresku 403 Forbidden
	// Korisnik jeste autentifikovan, ali nije autorizovan da pristupi resursu
	@GetMapping("/user/{userId}")
	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_USER')")

	public User loadById(@PathVariable Long userId) {
		return this.userService.findById(userId);
	}

	@GetMapping("/user/all")
	@PreAuthorize("hasRole('ADMIN')")
	public List<User> loadAll() {
		return this.userService.findAll();
	}

	@GetMapping("/whoami")
	@PreAuthorize("isAuthenticated()")
	public CurrentUserResponse user(Principal user) {
		return mapCurrentUser(this.userService.findByUsername(user.getName()));
	}
	
	@GetMapping("/foo")
    public Map<String, String> getFoo() {
        Map<String, String> fooObj = new HashMap<>();
        fooObj.put("foo", "bar");
        return fooObj;
    }

	private CurrentUserResponse mapCurrentUser(User user) {
		CurrentUserResponse response = new CurrentUserResponse();
		response.setId(user.getId());
		response.setUsername(user.getUsername());
		response.setRoles(user.getRoles().stream()
				.map(this::mapRole)
				.toList());
		response.setWorker(mapWorker(user.getWorker()));
		response.setPatient(mapPatient(user.getPatient()));
		return response;
	}

	private CurrentUserResponse.RoleItem mapRole(Role role) {
		CurrentUserResponse.RoleItem response = new CurrentUserResponse.RoleItem();
		response.setName(role.getName());
		return response;
	}

	private CurrentUserResponse.WorkerItem mapWorker(Worker worker) {
		if (worker == null) {
			return null;
		}

		CurrentUserResponse.WorkerItem response = new CurrentUserResponse.WorkerItem();
		response.setId(worker.getId());
		response.setFirstName(worker.getFirstName());
		response.setLastName(worker.getLastName());
		response.setEmail(worker.getEmail());

		if (worker instanceof MedicalStaff medicalStaff) {
			response.setEmployeeCategory(rs.ac.uns.ftn.springsecurityexample.model.EmployeeCategory.MEDICAL);
			response.setMedicalStaffType(medicalStaff.getMedicalStaffType());
		} else if (worker instanceof NonMedicalStaff nonMedicalStaff) {
			response.setEmployeeCategory(rs.ac.uns.ftn.springsecurityexample.model.EmployeeCategory.NON_MEDICAL);
			response.setNonMedicalStaffType(nonMedicalStaff.getNonMedicalStaffType());
		}

		return response;
	}

	private CurrentUserResponse.PatientItem mapPatient(Patient patient) {
		if (patient == null) {
			return null;
		}

		CurrentUserResponse.PatientItem response = new CurrentUserResponse.PatientItem();
		response.setId(patient.getId());
		response.setFirstName(patient.getFirstName());
		response.setLastName(patient.getLastName());
		response.setEmail(patient.getEmail());
		response.setPhone(patient.getPhone());
		return response;
	}
}
