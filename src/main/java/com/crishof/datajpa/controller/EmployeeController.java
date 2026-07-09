package com.crishof.datajpa.controller;

import com.crishof.datajpa.dto.projection.EmployeeSummaryProjection;
import com.crishof.datajpa.dto.request.EmployeeRequest;
import com.crishof.datajpa.dto.response.EmployeeDto;
import com.crishof.datajpa.dto.response.EmployeeSummaryDto;
import com.crishof.datajpa.dto.response.PagedResponseDto;
import com.crishof.datajpa.enums.EmployeeLevel;
import com.crishof.datajpa.specification.EmployeeFilter;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;

/*
 * CRUD + búsqueda + paginación de empleados.
 * Nunca expone entidades: siempre DTOs o proyecciones (corrección Jackson 3 / Boot 4).
 */
@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    private final com.crishof.datajpa.service.EmployeeService employeeService;

    public EmployeeController(com.crishof.datajpa.service.EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // GET /api/v1/employees?page=0&size=10&sortBy=salary&sortDir=desc
    @GetMapping
    public ResponseEntity<PagedResponseDto<EmployeeSummaryDto>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "salary") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(employeeService.findAll(page, size, sortBy, sortDir));
    }

    // GET /api/v1/employees/{id}
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.findById(id));
    }

    // POST /api/v1/employees
    @PostMapping
    public ResponseEntity<EmployeeDto> create(
            @Valid @RequestBody EmployeeRequest request,
            UriComponentsBuilder uriBuilder) {
        EmployeeDto created = employeeService.create(request);
        URI location = uriBuilder.path("/api/v1/employees/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    // PUT /api/v1/employees/{id}
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeDto> update(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.ok(employeeService.update(id, request));
    }

    // DELETE /api/v1/employees/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // GET /api/v1/employees/search?firstName=Alice&minSalary=70000&remote=true
    @GetMapping("/search")
    public ResponseEntity<PagedResponseDto<EmployeeSummaryProjection>> search(
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) BigDecimal minSalary,
            @RequestParam(required = false) BigDecimal maxSalary,
            @RequestParam(required = false) List<EmployeeLevel> levels,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hiredAfter,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hiredBefore,
            @RequestParam(required = false) Boolean remote,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        EmployeeFilter filter = new EmployeeFilter(
                firstName, minSalary, maxSalary, levels,
                departmentId, hiredAfter, hiredBefore, remote, null
        );

        return ResponseEntity.ok(employeeService.searchWithSpecification(filter, page, size));
    }
}
