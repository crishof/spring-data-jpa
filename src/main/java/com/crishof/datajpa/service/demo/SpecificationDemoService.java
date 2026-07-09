package com.crishof.datajpa.service.demo;

import com.crishof.datajpa.entity.Employee;
import com.crishof.datajpa.repository.EmployeeRepository;
import com.crishof.datajpa.specification.EmployeeFilter;
import com.crishof.datajpa.specification.EmployeeSpecification;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/*
 * Demostración de Specifications: filtros dinámicos componibles.
 */
@Service
@Transactional(readOnly = true)
public class SpecificationDemoService {

    private final EmployeeRepository employeeRepository;

    public SpecificationDemoService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // Specification compuesta desde un filtro completo
    public List<Employee> search(EmployeeFilter filter) {
        Specification<Employee> spec = EmployeeSpecification.fromFilter(filter);
        return employeeRepository.findAll(spec);
    }

    // Composición manual con .and(): activos + remotos + salario mínimo
    public List<Employee> seniorRemote(BigDecimal minSalary) {
        Specification<Employee> spec = EmployeeSpecification.isActive()
                .and(EmployeeSpecification.isRemote(true))
                .and(EmployeeSpecification.hasSalaryGreaterThan(minSalary));
        return employeeRepository.findAll(spec);
    }

    // Filtrar por departamento vía Specification
    public List<Employee> byDepartment(Long departmentId) {
        Specification<Employee> spec = EmployeeSpecification.isActive()
                .and(EmployeeSpecification.inDepartment(departmentId));
        return employeeRepository.findAll(spec);
    }
}
