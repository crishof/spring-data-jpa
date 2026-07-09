package com.crishof.datajpa.repository;

import com.crishof.datajpa.entity.Department;
import com.crishof.datajpa.entity.Employee;
import com.crishof.datajpa.enums.EmployeeLevel;
import com.crishof.datajpa.specification.EmployeeFilter;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.*;

import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/*
 * Implementación custom usando Criteria API directamente con EntityManager.
 * Demuestra cómo combinar lo mejor de Spring Data con Criteria API de JPA.
 *
 * IMPORTANTE: el nombre DEBE terminar en "Impl" (EmployeeRepository + Impl)
 * para que Spring Data la asocie automáticamente con la interface custom.
 */
public class EmployeeRepositoryCustomImpl implements EmployeeRepositoryCustom {

    private final EntityManager entityManager;

    public EmployeeRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Employee> findByComplexFilter(EmployeeFilter filter) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Employee> query = cb.createQuery(Employee.class);
        Root<Employee> root = query.from(Employee.class);

        // LEFT JOIN FETCH del departamento para evitar N+1.
        // Reutilizamos el mismo join (casteando Fetch a Join) para los filtros,
        // evitando así crear dos joins distintos sobre la misma asociación.
        // El objeto de Hibernate implementa tanto Fetch como Join; casteamos a
        // través de Object para reutilizar el mismo join en los filtros.
        Join<Employee, Department> department =
                (Join<Employee, Department>) (Object) root.fetch("department", JoinType.LEFT);

        List<Predicate> predicates = new ArrayList<>();

        // Filtros opcionales: solo añadir si no son null
        if (filter.firstName() != null) {
            predicates.add(cb.like(
                    cb.lower(root.get("firstName")),
                    "%" + filter.firstName().toLowerCase() + "%"
            ));
        }

        if (filter.minSalary() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("salary"), filter.minSalary()));
        }

        if (filter.maxSalary() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("salary"), filter.maxSalary()));
        }

        if (filter.levels() != null && !filter.levels().isEmpty()) {
            predicates.add(root.get("level").in(filter.levels()));
        }

        if (filter.hiredAfter() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("hireDate"), filter.hiredAfter()));
        }

        if (filter.departmentId() != null) {
            predicates.add(cb.equal(department.get("id"), filter.departmentId()));
        }

        query.where(cb.and(predicates.toArray(new Predicate[0])));
        query.orderBy(cb.desc(root.get("salary")));

        return entityManager.createQuery(query)
                .setMaxResults(filter.limit() != null ? filter.limit() : 50)
                .getResultList();
    }

    @Override
    public Map<EmployeeLevel, DoubleSummaryStatistics> getSalaryStatsByLevel() {
        // Usando JPQL para la query y Streams para el mapeo
        List<Employee> employees = entityManager
                .createQuery("SELECT e FROM Employee e WHERE e.active = true", Employee.class)
                .getResultList();

        return employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getLevel,
                        Collectors.summarizingDouble(e -> e.getSalary().doubleValue())
                ));
    }

    @Override
    public List<Employee> findTopEarnersByDepartment(int topN) {
        /*
         * Usando SQL window function ROW_NUMBER() vía native query.
         * Selecciona los N empleados mejor pagados de cada departamento.
         * Esta query no se puede expresar en JPQL estándar → native query.
         */
        String sql = """
                WITH ranked AS (
                    SELECT e.*,
                           ROW_NUMBER() OVER (
                               PARTITION BY e.department_id
                               ORDER BY e.salary DESC
                           ) AS rn
                    FROM employees e
                    WHERE e.department_id IS NOT NULL
                      AND e.active = true
                )
                SELECT id, first_name, last_name, email, salary, level, hire_date,
                       active, remote, department_id, created_by, modified_by,
                       created_at, updated_at
                FROM ranked WHERE rn <= :topN
                """;

        // Para native queries con entidades, usar entityManager directamente
        // (Spring Data no soporta window functions en @Query sobre entidades).
        @SuppressWarnings("unchecked")
        List<Employee> result = entityManager
                .createNativeQuery(sql, Employee.class)
                .setParameter("topN", topN)
                .getResultList();
        return result;
    }
}
