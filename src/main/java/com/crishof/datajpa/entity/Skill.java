package com.crishof.datajpa.entity;

import com.crishof.datajpa.enums.SkillCategory;
import jakarta.persistence.*;

/*
 * @Entity con enum SkillCategory.
 * Catálogo de habilidades técnicas referenciadas desde employee_skills.
 */
@Entity
@Table(name = "skills")
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private SkillCategory category;

    protected Skill() {
    }

    public Skill(String name, SkillCategory category) {
        this.name = name;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public SkillCategory getCategory() {
        return category;
    }

    public void setCategory(SkillCategory category) {
        this.category = category;
    }

    @Override
    public String toString() {
        return "Skill{id=" + id + ", name='" + name + '\'' + ", category=" + category + '}';
    }
}
