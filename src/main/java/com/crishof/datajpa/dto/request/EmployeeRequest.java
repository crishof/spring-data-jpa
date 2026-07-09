package com.crishof.datajpa.dto.request;

import com.crishof.datajpa.enums.EmployeeLevel;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

/*
 * Request de creación/actualización de empleado, con validación Bean Validation.
 */
public record EmployeeRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String firstName,

        @NotBlank(message = "El apellido es obligatorio")
        String lastName,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email debe tener un formato válido")
        String email,

        @NotNull(message = "El salario es obligatorio")
        @Positive(message = "El salario debe ser positivo")
        BigDecimal salary,

        @NotNull(message = "El nivel es obligatorio")
        EmployeeLevel level,

        @NotNull(message = "La fecha de contratación es obligatoria")
        LocalDate hireDate,

        // Opcional: puede crearse un empleado sin departamento
        Long departmentId,

        // Opcional: por defecto false si no se envía
        Boolean remote
) {
}
