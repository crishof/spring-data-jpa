package com.crishof.datajpa.service;

import com.crishof.datajpa.dto.projection.EmployeeSummaryProjection;
import com.crishof.datajpa.dto.request.EmployeeRequest;
import com.crishof.datajpa.dto.response.EmployeeDto;
import com.crishof.datajpa.dto.response.EmployeeSummaryDto;
import com.crishof.datajpa.dto.response.PagedResponseDto;
import com.crishof.datajpa.specification.EmployeeFilter;

/*
 * Contrato del servicio de empleados.
 * Separar interface e implementación permite mockear el servicio en tests
 * y cambiar la implementación sin afectar a los controllers.
 */
public interface EmployeeService {

    EmployeeDto create(EmployeeRequest request);

    EmployeeDto findById(Long id);

    EmployeeDto update(Long id, EmployeeRequest request);

    void delete(Long id);

    PagedResponseDto<EmployeeSummaryDto> findAll(int page, int size, String sortBy, String sortDir);

    PagedResponseDto<EmployeeSummaryProjection> searchWithSpecification(
            EmployeeFilter filter, int page, int size);

    void transferDepartment(Long employeeId, Long newDepartmentId) throws Exception;
}
