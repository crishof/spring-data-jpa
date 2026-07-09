package com.crishof.datajpa.service.demo;

import com.crishof.datajpa.dto.projection.EmployeeNameProjection;
import com.crishof.datajpa.dto.projection.EmployeeSummaryProjection;
import com.crishof.datajpa.dto.response.EmployeeSummaryDto;
import com.crishof.datajpa.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/*
 * Demostración de proyecciones: interface-based, class-based y dynamic.
 */
@Service
@Transactional(readOnly = true)
public class ProjectionDemoService {

    private final EmployeeRepository employeeRepository;

    public ProjectionDemoService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // Interface-based projection: proxy generado por Spring Data
    public List<EmployeeSummaryProjection> interfaceProjection() {
        return employeeRepository.findActiveSummaries();
    }

    // Class-based projection (record) vía constructor expression JPQL
    public List<EmployeeSummaryDto> classProjection(Long departmentId) {
        return employeeRepository.findSummaryByDepartment(departmentId);
    }

    // Dynamic projection: solo nombre (misma query, distinto tipo de retorno)
    public List<EmployeeNameProjection> nameProjection() {
        return employeeRepository.findByActive(true, EmployeeNameProjection.class);
    }

    // Dynamic projection: DTO completo ligero
    public List<EmployeeSummaryDto> dynamicSummary() {
        return employeeRepository.findByActive(true, EmployeeSummaryDto.class);
    }
}
