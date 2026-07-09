package com.crishof.datajpa.enums;

/*
 * Nivel del empleado dentro de la organización.
 * Se persiste como String (@Enumerated(EnumType.STRING)) para legibilidad en la BD.
 */
public enum EmployeeLevel {
    JUNIOR,
    MID,
    SENIOR,
    LEAD
}
