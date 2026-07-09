package com.crishof.datajpa.controller.demo;

import com.crishof.datajpa.dto.projection.DepartmentStatsProjection;
import com.crishof.datajpa.entity.Employee;
import com.crishof.datajpa.enums.EmployeeLevel;
import com.crishof.datajpa.service.demo.QueryMethodsDemoService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;

/*
 * Demo de derived query methods, @Query y proyecciones agregadas.
 * Las entidades Employee son seguras de serializar: todas sus relaciones
 * llevan @JsonIgnore (solo se exponen campos escalares).
 */
@RestController
@RequestMapping("/api/demo/query-methods")
public class QueryMethodsDemoController {

    private final QueryMethodsDemoService service;

    public QueryMethodsDemoController(QueryMethodsDemoService service) {
        this.service = service;
    }

    @GetMapping("/by-level/{level}")
    public List<Employee> byLevel(@PathVariable EmployeeLevel level) {
        return service.byLevel(level);
    }

    @GetMapping("/top-earners")
    public List<Employee> topEarners() {
        return service.topEarners();
    }

    @GetMapping("/by-salary-range")
    public List<Employee> bySalaryRange(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max) {
        return service.bySalaryRange(min, max);
    }

    @GetMapping("/no-department")
    public List<Employee> noDepartment() {
        return service.withoutDepartment();
    }

    @GetMapping("/salary-stats")
    public Map<EmployeeLevel, DoubleSummaryStatistics> salaryStats() {
        return service.salaryStatsByLevel();
    }

    @GetMapping("/department-stats")
    public List<DepartmentStatsProjection> departmentStats() {
        return service.departmentStats();
    }
}
