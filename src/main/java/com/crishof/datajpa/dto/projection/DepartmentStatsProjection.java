package com.crishof.datajpa.dto.projection;

import java.math.BigDecimal;

/*
 * Proyección con datos agregados: combina GROUP BY con interface projection.
 * Los nombres de los getters deben coincidir con los alias de la query.
 */
public interface DepartmentStatsProjection {

    String getDepartmentName();

    Long getEmployeeCount();

    Double getAverageSalary();

    BigDecimal getMaxSalary();

    BigDecimal getMinSalary();
}
