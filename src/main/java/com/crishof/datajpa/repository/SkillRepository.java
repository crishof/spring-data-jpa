package com.crishof.datajpa.repository;

import com.crishof.datajpa.entity.Skill;
import com.crishof.datajpa.enums.SkillCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/*
 * Repositorio del catálogo de habilidades.
 */
public interface SkillRepository extends JpaRepository<Skill, Long> {

    Optional<Skill> findByName(String name);

    List<Skill> findByCategory(SkillCategory category);
}
