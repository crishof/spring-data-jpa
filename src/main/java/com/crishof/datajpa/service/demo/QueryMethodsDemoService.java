package com.crishof.datajpa.service.demo;

import com.crishof.datajpa.dto.projection.DepartmentStatsProjection;
import com.crishof.datajpa.entity.Employee;
import com.crishof.datajpa.enums.EmployeeLevel;
import com.crishof.datajpa.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;

/*
 * Demostración de derived query methods y @Query.
 * Cada método expone un tipo distinto de consulta de Spring Data JPA.
 */
@Service
@Transactional(readOnly = true)
public class QueryMethodsDemoService {

    private final EmployeeRepository employeeRepository;

    public QueryMethodsDemoService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // Derived query por enum
    public List<Employee> byLevel(EmployeeLevel level) {
        return employeeRepository.findByLevel(level);
    }

    // Top N ordenado por salario descendente
    public List<Employee> topEarners() {
        return employeeRepository.findTop5ByOrderBySalaryDesc();
    }

    // Rango de salario (BETWEEN)
    public List<Employee> bySalaryRange(BigDecimal min, BigDecimal max) {
        return employeeRepository.findBySalaryBetween(min, max);
    }

    // Null check: empleados sin departamento
    public List<Employee> withoutDepartment() {
        return employeeRepository.findByDepartmentIsNull();
    }

    // Custom repository (Criteria API + Streams): estadísticas por nivel
    public Map<EmployeeLevel, DoubleSummaryStatistics> salaryStatsByLevel() {
        return employeeRepository.getSalaryStatsByLevel();
    }

    // Interface projection con agregación: estadísticas por departamento
    public List<DepartmentStatsProjection> departmentStats() {
        return employeeRepository.findDepartmentStats();
    }
}
