package com.crishof.datajpa.enums;

/*
 * Nivel de dominio de una habilidad por parte de un empleado.
 * Se usa como campo extra en la tabla de unión employee_skills (@ElementCollection).
 */
public enum SkillProficiency {
    BASIC,
    INTERMEDIATE,
    ADVANCED,
    EXPERT
}
