package com.crishof.datajpa.dto.projection;

import com.crishof.datajpa.entity.Employee;
import com.crishof.datajpa.enums.EmployeeLevel;

import java.math.BigDecimal;

/*
 * Implementación concreta de EmployeeSummaryProjection a partir de una entidad.
 *
 * Motivo: las Specifications (JpaSpecificationExecutor) no soportan proyecciones
 * de interface directamente en Spring Boot 4, así que cuando el servicio filtra
 * con Specifications y quiere devolver una proyección, mapea manualmente cada
 * Employee a esta clase (que implementa la misma interface).
 */
public class EmployeeSummaryProjectionImpl implements EmployeeSummaryProjection {

    private final Long id;
    private final String firstName;
    private final String lastName;
    private final BigDecimal salary;
    private final EmployeeLevel level;
    private final String departmentName;

    public EmployeeSummaryProjectionImpl(Employee employee) {
        this.id = employee.getId();
        this.firstName = employee.getFirstName();
        this.lastName = employee.getLastName();
        this.salary = employee.getSalary();
        this.level = employee.getLevel();
        this.departmentName = employee.getDepartment() != null
                ? employee.getDepartment().getName()
                : null;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public String getFirstName() {
        return firstName;
    }

    @Override
    public String getLastName() {
        return lastName;
    }

    @Override
    public BigDecimal getSalary() {
        return salary;
    }

    @Override
    public EmployeeLevel getLevel() {
        return level;
    }

    @Override
    public String getDepartmentName() {
        return departmentName;
    }
}
