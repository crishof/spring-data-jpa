package com.crishof.datajpa.specification;

import com.crishof.datajpa.entity.Department;
import com.crishof.datajpa.entity.Employee;
import com.crishof.datajpa.enums.EmployeeLevel;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/*
 * Specification<T>: patrón que encapsula un criterio de filtrado JPA.
 *
 * Ventajas sobre Criteria API directa:
 * - Composable: spec1.and(spec2).or(spec3)
 * - Reutilizable: definir una vez, usar en múltiples queries
 * - Testeable: cada spec se puede probar independientemente
 * - Legible: nombre descriptivo vs código Criteria verboso
 *
 * Para usar Specifications, el repositorio debe extender JpaSpecificationExecutor<T>.
 * Spring Data genera automáticamente las implementaciones de:
 *   findAll(Specification<T>)
 *   findAll(Specification<T>, Pageable)
 *   findOne(Specification<T>)
 *   count(Specification<T>)
 *   exists(Specification<T>)
 *
 * Convención: clase de utilidad con métodos estáticos, un método por criterio.
 */
public final class EmployeeSpecification {

    // Constructor privado: clase de utilidad, no instanciar
    private EmployeeSpecification() {
    }

    /*
     * hasLevel: filtra empleados por nivel.
     * La lambda recibe (root, query, cb) — los tres parámetros de Specification.
     * root: referencia a la entidad Employee
     * query: CriteriaQuery (permite subqueries)
     * cb: CriteriaBuilder (crea predicados)
     */
    public static Specification<Employee> hasLevel(EmployeeLevel level) {
        return (root, query, cb) ->
                level == null ? cb.conjunction() : cb.equal(root.get("level"), level);
        // cb.conjunction() = predicado que siempre es verdadero (equivale a no filtrar)
    }

    public static Specification<Employee> isActive() {
        return (root, query, cb) -> cb.isTrue(root.get("active"));
    }

    public static Specification<Employee> isRemote(Boolean remote) {
        return (root, query, cb) ->
                remote == null ? cb.conjunction() : cb.equal(root.get("remote"), remote);
    }

    public static Specification<Employee> hasSalaryGreaterThan(BigDecimal minSalary) {
        return (root, query, cb) ->
                minSalary == null ? cb.conjunction()
                        : cb.greaterThanOrEqualTo(root.get("salary"), minSalary);
    }

    public static Specification<Employee> hasSalaryLessThan(BigDecimal maxSalary) {
        return (root, query, cb) ->
                maxSalary == null ? cb.conjunction()
                        : cb.lessThanOrEqualTo(root.get("salary"), maxSalary);
    }

    public static Specification<Employee> inDepartment(Long departmentId) {
        return (root, query, cb) -> {
            if (departmentId == null) return cb.conjunction();
            // JOIN al departamento para filtrar por su ID
            Join<Employee, Department> dept = root.join("department", JoinType.LEFT);
            return cb.equal(dept.get("id"), departmentId);
        };
    }

    public static Specification<Employee> hiredAfter(LocalDate date) {
        return (root, query, cb) ->
                date == null ? cb.conjunction()
                        : cb.greaterThanOrEqualTo(root.get("hireDate"), date);
    }

    public static Specification<Employee> hiredBefore(LocalDate date) {
        return (root, query, cb) ->
                date == null ? cb.conjunction()
                        : cb.lessThanOrEqualTo(root.get("hireDate"), date);
    }

    public static Specification<Employee> nameContains(String name) {
        return (root, query, cb) -> {
            if (name == null || name.isBlank()) return cb.conjunction();
            String pattern = "%" + name.toLowerCase() + "%";
            // OR entre firstName y lastName
            return cb.or(
                    cb.like(cb.lower(root.get("firstName")), pattern),
                    cb.like(cb.lower(root.get("lastName")), pattern)
            );
        };
    }

    public static Specification<Employee> levelIn(List<EmployeeLevel> levels) {
        return (root, query, cb) ->
                (levels == null || levels.isEmpty()) ? cb.conjunction()
                        : root.get("level").in(levels);
    }

    /*
     * Specification combinada: construye un filtro completo desde EmployeeFilter.
     * Combina múltiples specs con .and() para máxima flexibilidad.
     *
     * Usar en el servicio:
     *   Specification<Employee> spec = EmployeeSpecification.fromFilter(filter);
     *   employeeRepository.findAll(spec, pageable);
     */
    public static Specification<Employee> fromFilter(EmployeeFilter filter) {
        return Specification.where(nameContains(filter.firstName()))
                .and(isActive())
                .and(hasSalaryGreaterThan(filter.minSalary()))
                .and(hasSalaryLessThan(filter.maxSalary()))
                .and(levelIn(filter.levels()))
                .and(inDepartment(filter.departmentId()))
                .and(hiredAfter(filter.hiredAfter()))
                .and(hiredBefore(filter.hiredBefore()))
                .and(isRemote(filter.remote()));
    }
}
