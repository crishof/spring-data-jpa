package com.crishof.datajpa.specification;

import com.crishof.datajpa.enums.EmployeeLevel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/*
 * Record de parámetros de filtrado para Specifications.
 * Todos los campos son opcionales (null = no filtrar ese campo).
 */
public record EmployeeFilter(
        String firstName,
        BigDecimal minSalary,
        BigDecimal maxSalary,
        List<EmployeeLevel> levels,
        Long departmentId,
        LocalDate hiredAfter,
        LocalDate hiredBefore,
        Boolean remote,
        Integer limit  // para la implementación custom (Criteria API)
) {
}
