package com.crishof.datajpa.repository;

import com.crishof.datajpa.entity.Project;
import com.crishof.datajpa.enums.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/*
 * Repositorio de proyectos con derived queries sobre el enum ProjectStatus.
 */
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByStatus(ProjectStatus status);

    long countByStatus(ProjectStatus status);
}
