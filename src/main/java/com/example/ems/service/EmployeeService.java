package com.example.ems.service;

import com.example.ems.dto.EmployeeRequestDto;
import com.example.ems.dto.EmployeeResponseDto;
import com.example.ems.dto.PageResponseDto;
import com.example.ems.exception.DuplicateResourceException;
import com.example.ems.exception.ResourceNotFoundException;
import com.example.ems.model.Employee;
import com.example.ems.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("name", "email", "department", "designation", "salary", "createdAt");

    private final EmployeeRepository employeeRepository;

    public EmployeeResponseDto createEmployee(EmployeeRequestDto request) {
        validateEmailUniqueness(request.getEmail(), null);

        Employee employee = Employee.builder()
                .name(request.getName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .phone(request.getPhone().trim())
                .department(request.getDepartment().trim())
                .designation(request.getDesignation().trim())
                .salary(request.getSalary())
                .createdAt(Instant.now())
                .build();

        Employee savedEmployee = employeeRepository.save(employee);
        log.info("Employee created with id={}", savedEmployee.getId());
        return mapToResponse(savedEmployee);
    }

    public PageResponseDto<EmployeeResponseDto> getAllEmployees(int page, int size, String sortBy, String sortDirection) {
        String validatedSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "createdAt";
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(direction, validatedSortBy));
        Page<Employee> employeePage = employeeRepository.findAll(pageRequest);

        return PageResponseDto.<EmployeeResponseDto>builder()
                .content(employeePage.getContent().stream().map(this::mapToResponse).toList())
                .page(employeePage.getNumber())
                .size(employeePage.getSize())
                .totalElements(employeePage.getTotalElements())
                .totalPages(employeePage.getTotalPages())
                .sortBy(validatedSortBy)
                .sortDirection(direction.name())
                .build();
    }

    public EmployeeResponseDto getEmployeeById(String id) {
        return mapToResponse(findEmployeeById(id));
    }

    public EmployeeResponseDto updateEmployee(String id, EmployeeRequestDto request) {
        Employee employee = findEmployeeById(id);
        validateEmailUniqueness(request.getEmail(), id);

        employee.setName(request.getName().trim());
        employee.setEmail(request.getEmail().trim().toLowerCase());
        employee.setPhone(request.getPhone().trim());
        employee.setDepartment(request.getDepartment().trim());
        employee.setDesignation(request.getDesignation().trim());
        employee.setSalary(request.getSalary());

        Employee updatedEmployee = employeeRepository.save(employee);
        log.info("Employee updated with id={}", updatedEmployee.getId());
        return mapToResponse(updatedEmployee);
    }

    public void deleteEmployee(String id) {
        Employee employee = findEmployeeById(id);
        employeeRepository.delete(employee);
        log.info("Employee deleted with id={}", id);
    }

    private Employee findEmployeeById(String id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    private void validateEmailUniqueness(String email, String currentEmployeeId) {
        String normalizedEmail = email.trim().toLowerCase();
        boolean exists = currentEmployeeId == null
                ? employeeRepository.existsByEmail(normalizedEmail)
                : employeeRepository.existsByEmailAndIdNot(normalizedEmail, currentEmployeeId);

        if (exists) {
            throw new DuplicateResourceException("Employee email already exists");
        }
    }

    private EmployeeResponseDto mapToResponse(Employee employee) {
        return EmployeeResponseDto.builder()
                .id(employee.getId())
                .name(employee.getName())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .department(employee.getDepartment())
                .designation(employee.getDesignation())
                .salary(employee.getSalary())
                .createdAt(employee.getCreatedAt())
                .build();
    }
}
