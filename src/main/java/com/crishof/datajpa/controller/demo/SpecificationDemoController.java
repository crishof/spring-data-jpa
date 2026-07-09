package com.crishof.datajpa.controller.demo;

import com.crishof.datajpa.entity.Employee;
import com.crishof.datajpa.enums.EmployeeLevel;
import com.crishof.datajpa.service.demo.SpecificationDemoService;
import com.crishof.datajpa.specification.EmployeeFilter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/*
 * Demo de Specifications: filtros dinámicos componibles.
 */
@RestController
@RequestMapping("/api/demo/specifications")
public class SpecificationDemoController {

    private final SpecificationDemoService service;

    public SpecificationDemoController(SpecificationDemoService service) {
        this.service = service;
    }

    @GetMapping("/search")
    public List<Employee> search(
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) BigDecimal minSalary,
            @RequestParam(required = false) BigDecimal maxSalary,
            @RequestParam(required = false) List<EmployeeLevel> levels,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hiredAfter,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hiredBefore,
            @RequestParam(required = false) Boolean remote) {

        EmployeeFilter filter = new EmployeeFilter(
                firstName, minSalary, maxSalary, levels,
                departmentId, hiredAfter, hiredBefore, remote, null
        );
        return service.search(filter);
    }

    @GetMapping("/senior-remote")
    public List<Employee> seniorRemote(
            @RequestParam(defaultValue = "0") BigDecimal minSalary) {
        return service.seniorRemote(minSalary);
    }

    @GetMapping("/by-department/{id}")
    public List<Employee> byDepartment(@PathVariable Long id) {
        return service.byDepartment(id);
    }
}
