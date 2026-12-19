package in.ashokit.service;

import in.ashokit.dto.EmployeeRequest;
import in.ashokit.dto.EmployeeResponse;
import in.ashokit.entity.Employee;
import in.ashokit.exception.DuplicateEmailException;
import in.ashokit.exception.EmployeeNotFoundException;
import in.ashokit.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class EmployeeService {

	private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

	private final EmployeeRepository repository;

	public EmployeeService(EmployeeRepository repository) {
		this.repository = repository;
	}

	public List<EmployeeResponse> findAll() {
		log.trace("Entering findAll()");
		List<EmployeeResponse> employees = repository.findAll()
			.stream()
			.map(EmployeeResponse::from)
			.toList();
		log.debug("Fetched {} employee(s) from the database", employees.size());
		return employees;
	}

	public EmployeeResponse findById(Long id) {
		log.trace("Entering findById(id={})", id);
		Employee employee = getEmployee(id);
		log.debug("Found employee id={}", id);
		return EmployeeResponse.from(employee);
	}

	public EmployeeResponse create(EmployeeRequest request) {
		log.trace("Entering create()");
		String email =request.email().toLowerCase();
		log.debug("Checking that the email of the new employee is unique");
		if (repository.existsByEmail(email)) {
			throw new DuplicateEmailException();
		}
		Employee employee = new Employee();
		apply(request, email, employee);
		Employee saved = repository.saveAndFlush(employee);
		log.info("Employee created: id={}", saved.getId());
		return EmployeeResponse.from(saved);
	}

	public EmployeeResponse update(Long id, EmployeeRequest request) {
		log.trace("Entering update(id={})", id);
		Employee employee = getEmployee(id);
		String email = request.email().toLowerCase();
		log.debug("Checking that the new email of employee id={} is unique", id);
		if (repository.existsByEmailAndIdNot(email, id)) {
			throw new DuplicateEmailException();
		}
		apply(request, email, employee);
		// Flush now so that the success message is only logged if the SQL succeeded
		Employee saved = repository.saveAndFlush(employee);
		log.info("Employee updated: id={}", id);
		return EmployeeResponse.from(saved);
	}

	public void delete(Long id) {
		log.trace("Entering delete(id={})", id);
		repository.delete(getEmployee(id));
		repository.flush();
		log.info("Employee deleted: id={}", id);
	}

	private Employee getEmployee(Long id) {
		return repository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
	}



	private static void apply(EmployeeRequest request, String email, Employee employee) {
		log.trace("Copying request fields to the employee entity");
		employee.setFirstName(request.firstName());
		employee.setLastName(request.lastName());
		employee.setEmail(email);
		employee.setDepartment(request.department());
		employee.setSalary(request.salary());
	}

}
