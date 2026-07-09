package com.crishof.datajpa.repository;

import com.crishof.datajpa.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/*
 * Repositorio de departamentos: CRUD estándar de JpaRepository
 * más un par de derived queries de conveniencia.
 */
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Optional<Department> findByName(String name);

    boolean existsByName(String name);
}
