package com.crishof.datajpa.dto.response;

import com.crishof.datajpa.enums.EmployeeLevel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/*
 * DTO completo para respuesta de la API.
 * Incluye el nombre del departamento (evitar N+1 en el cliente).
 * Se mapea manualmente en el servicio desde la entidad Employee.
 */
public record EmployeeDto(
        Long id,
        String firstName,
        String lastName,
        String email,
        BigDecimal salary,
        EmployeeLevel level,
        LocalDate hireDate,
        Boolean active,
        Boolean remote,
        String departmentName,  // desnormalizado para evitar llamada extra al cliente
        String createdBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
