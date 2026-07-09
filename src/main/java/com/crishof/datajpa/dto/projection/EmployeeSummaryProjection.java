package com.crishof.datajpa.dto.projection;

import com.crishof.datajpa.enums.EmployeeLevel;

import java.math.BigDecimal;

/*
 * Interface-based projection: Spring Data genera un proxy en runtime
 * que implementa esta interface, mapeando cada getter al alias de la query.
 *
 * Convención: getXxx() mapea al alias 'xxx' en la query JPQL.
 * Ej: getDepartmentName() mapea a 'departmentName' en SELECT ... as departmentName
 *
 * Ventajas vs class-based:
 * - Más concisa (no necesita constructor)
 * - Puede tener métodos default con lógica
 *
 * Desventajas vs class-based:
 * - Proxy dinámico: algo más lento (mínimo en práctica)
 * - Puede tener comportamiento inesperado con datos null
 */
public interface EmployeeSummaryProjection {

    Long getId();

    String getFirstName();

    String getLastName();

    BigDecimal getSalary();

    EmployeeLevel getLevel();

    String getDepartmentName();

    // Método default: lógica en la proyección sin tocar el repositorio
    default String getFullName() {
        return getFirstName() + " " + getLastName();
    }

    default boolean isSenior() {
        return getSalary() != null && getSalary().compareTo(new BigDecimal("75000")) > 0;
    }
}
