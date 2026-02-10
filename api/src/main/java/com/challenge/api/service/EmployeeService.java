package com.challenge.api.service;

import com.challenge.api.model.CreateEmployeeRequest;
import com.challenge.api.model.Employee;
import com.challenge.api.model.SimpleEmployee;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EmployeeService {

    private final ConcurrentHashMap<UUID, Employee> employeesById = new ConcurrentHashMap<>();

    public EmployeeService() {
        Employee a = buildMock("Jane", "Doe", "Software Engineer", "jane.doe@example.com", 23, 85000);
        Employee b = buildMock("John", "Smith", "Analyst", "john.smith@example.com", 26, 72000);
        employeesById.put(a.getUuid(), a);
        employeesById.put(b.getUuid(), b);
    }

    public List<Employee> getAllEmployees() {
        return new ArrayList<>(employeesById.values());
    }

    public Employee getEmployeeByUuid(UUID uuid) {
        Employee employee = employeesById.get(uuid);
        if (employee == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found.");
        }
        return employee;
    }

    public Employee createEmployee(CreateEmployeeRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required.");
        }

        String firstName = safeTrim(request.getFirstName());
        String lastName = safeTrim(request.getLastName());

        if (firstName.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "firstName is required.");
        }
        if (lastName.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "lastName is required.");
        }

        SimpleEmployee employee = new SimpleEmployee();
        employee.setUuid(UUID.randomUUID());
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setJobTitle(nullIfBlank(request.getJobTitle()));
        employee.setEmail(nullIfBlank(request.getEmail()));
        employee.setAge(request.getAge());
        employee.setSalary(request.getSalary());
        employee.setContractHireDate(Instant.now());
        employee.setContractTerminationDate(null);

        employeesById.put(employee.getUuid(), employee);
        return employee;
    }

    private Employee buildMock(String firstName, String lastName, String jobTitle, String email, Integer age, Integer salary) {
        SimpleEmployee employee = new SimpleEmployee();
        employee.setUuid(UUID.randomUUID());
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setJobTitle(jobTitle);
        employee.setEmail(email);
        employee.setAge(age);
        employee.setSalary(salary);
        employee.setContractHireDate(Instant.now());
        employee.setContractTerminationDate(null);
        return employee;
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    private String nullIfBlank(String value) {
        String trimmed = safeTrim(value);
        return trimmed.isEmpty() ? null : trimmed;
    }
}
