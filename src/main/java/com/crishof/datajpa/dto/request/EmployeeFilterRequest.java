package com.crishof.datajpa.dto.request;

import com.crishof.datajpa.enums.EmployeeLevel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/*
 * Parámetros de búsqueda para el endpoint de search.
 * Todos opcionales (null = no filtrar por ese campo).
 * Se traduce a un EmployeeFilter para construir la Specification.
 */
public record EmployeeFilterRequest(
        String name,
        BigDecimal minSalary,
        BigDecimal maxSalary,
        List<EmployeeLevel> levels,
        Long departmentId,
        LocalDate hiredAfter,
        LocalDate hiredBefore,
        Boolean remote,
        Integer page,
        Integer size
) {
}
