package in.ashokit.controller;

import java.net.URI;
import java.util.List;

import in.ashokit.dto.EmployeeRequest;
import in.ashokit.dto.EmployeeResponse;
import in.ashokit.service.EmployeeService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

	private static final Logger log = LoggerFactory.getLogger(EmployeeController.class);

	private final EmployeeService service;

	public EmployeeController(EmployeeService service) {
		this.service = service;
	}

	@GetMapping
	public List<EmployeeResponse> findAll() {
		log.debug("GET /api/employees");
		return service.findAll();
	}

	@GetMapping("/{id}")
	public EmployeeResponse findById(@PathVariable Long id) {
		log.debug("GET /api/employees/{}", id);
		return service.findById(id);
	}

	@PostMapping
	public ResponseEntity<EmployeeResponse> create(@RequestBody EmployeeRequest request) {
		log.debug("POST /api/employees");
		EmployeeResponse created = service.create(request);
		return new ResponseEntity<>(created, HttpStatus.CREATED);
	}

	@PutMapping("/{id}")
	public EmployeeResponse update(@PathVariable Long id, @RequestBody EmployeeRequest request) {
		log.debug("PUT /api/employees/{}", id);
		return service.update(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		log.debug("DELETE /api/employees/{}", id);
		service.delete(id);
	}

}
