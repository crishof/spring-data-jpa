package com.crishof.datajpa.entity;

import com.crishof.datajpa.enums.SkillProficiency;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.util.Objects;

/*
 * @Embeddable para la tabla de unión employee_skills con campo extra 'proficiency'.
 *
 * Cuando una relación @ManyToMany tiene columnas adicionales en la tabla de unión,
 * hay dos opciones:
 * 1. @ElementCollection + @Embeddable (este ejemplo): sencillo, sin PK propia
 * 2. Entidad intermedia (EmployeeSkillEntity): más flexible, pero más verboso
 *
 * Usamos @ElementCollection aquí porque 'proficiency' es un dato simple
 * y no necesitamos hacer queries independientes sobre la tabla de unión.
 */
@Embeddable
public class EmployeeSkill {

    /*
     * FK a skills: referencia al ID de la habilidad.
     * No usamos @ManyToOne para mantener la simplicidad de @Embeddable.
     */
    @Column(name = "skill_id", nullable = false)
    private Long skillId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SkillProficiency proficiency = SkillProficiency.INTERMEDIATE;

    // @Embeddable requiere constructor vacío
    public EmployeeSkill() {
    }

    public EmployeeSkill(Long skillId, SkillProficiency proficiency) {
        this.skillId = skillId;
        this.proficiency = proficiency;
    }

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public SkillProficiency getProficiency() {
        return proficiency;
    }

    public void setProficiency(SkillProficiency proficiency) {
        this.proficiency = proficiency;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmployeeSkill that = (EmployeeSkill) o;
        return Objects.equals(skillId, that.skillId) && proficiency == that.proficiency;
    }

    @Override
    public int hashCode() {
        return Objects.hash(skillId, proficiency);
    }
}
