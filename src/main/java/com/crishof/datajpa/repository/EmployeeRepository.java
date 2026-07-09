package com.crishof.datajpa.repository;

import com.crishof.datajpa.dto.projection.DepartmentStatsProjection;
import com.crishof.datajpa.dto.projection.EmployeeSummaryProjection;
import com.crishof.datajpa.dto.response.EmployeeSummaryDto;
import com.crishof.datajpa.entity.Employee;
import com.crishof.datajpa.enums.EmployeeLevel;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/*
 * Repositorio central del proyecto: demuestra TODOS los features
 * de Spring Data JPA en una sola interfaz.
 *
 * Jerarquía de repositorios Spring Data JPA:
 *
 * Repository (marcador vacío)
 *   └── CrudRepository<T, ID>
 *         save, findById, findAll, deleteById, count, existsById
 *       └── PagingAndSortingRepository<T, ID>
 *             findAll(Pageable), findAll(Sort)
 *           └── JpaRepository<T, ID>
 *                 flush, saveAndFlush, deleteAllInBatch, findAllById
 *                 getReferenceById (antes getOne — carga lazy sin query)
 *
 * JpaSpecificationExecutor<T> (mixin separado):
 *   findAll(Specification), findOne(Specification), count(Specification)
 *   → habilita el uso de Specifications para filtros dinámicos
 *
 * EmployeeRepositoryCustom: métodos con implementación propia (Criteria API).
 */
public interface EmployeeRepository
        extends JpaRepository<Employee, Long>,
        JpaSpecificationExecutor<Employee>,
        EmployeeRepositoryCustom {

    /*
     * ═══════════════════════════════════════════════════
     * 1. DERIVED QUERY METHODS (métodos derivados del nombre)
     * ═══════════════════════════════════════════════════
     *
     * Spring Data JPA analiza el nombre del método y genera el JPQL automáticamente.
     * Estructura: [find|count|exists|delete]By[Condición][And|Or][Condición]...
     */

    // --- Búsquedas simples ---
    Optional<Employee> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Employee> findByActive(Boolean active);

    List<Employee> findByRemote(Boolean remote);

    List<Employee> findByLevel(EmployeeLevel level);

    // --- Búsquedas en relaciones (@ManyToOne) ---
    List<Employee> findByDepartmentId(Long departmentId);

    List<Employee> findByDepartmentName(String departmentName);
    // Spring Data traversa la relación automáticamente:
    // findByDepartmentName → JOIN departments ON employees.department_id = departments.id
    // WHERE departments.name = :departmentName

    // --- Condiciones combinadas ---
    List<Employee> findByActiveAndRemote(Boolean active, Boolean remote);

    List<Employee> findByLevelAndDepartmentId(EmployeeLevel level, Long departmentId);

    List<Employee> findByActiveOrRemote(Boolean active, Boolean remote);

    // --- Operadores de comparación ---
    List<Employee> findBySalaryGreaterThan(BigDecimal salary);

    List<Employee> findBySalaryLessThanEqual(BigDecimal salary);

    List<Employee> findBySalaryBetween(BigDecimal min, BigDecimal max);

    List<Employee> findByHireDateAfter(LocalDate date);

    List<Employee> findByHireDateBefore(LocalDate date);

    List<Employee> findByHireDateBetween(LocalDate from, LocalDate to);

    // --- Like y búsquedas de texto ---
    // Containing genera: WHERE LOWER(first_name) LIKE '%term%'
    List<Employee> findByFirstNameContainingIgnoreCase(String term);

    List<Employee> findByLastNameStartingWith(String prefix);

    // --- Null checks ---
    List<Employee> findByDepartmentIsNull();    // empleados sin departamento asignado

    List<Employee> findByDepartmentIsNotNull(); // empleados con departamento

    // --- In (lista de valores) ---
    List<Employee> findByLevelIn(List<EmployeeLevel> levels);

    List<Employee> findByDepartmentIdIn(List<Long> departmentIds);

    // --- Top y First: limitar resultados ---
    Optional<Employee> findFirstByOrderBySalaryDesc();  // empleado mejor pagado

    Optional<Employee> findFirstByOrderBySalaryAsc();   // empleado peor pagado

    List<Employee> findTop5ByOrderBySalaryDesc();        // top 5 mejor pagados

    List<Employee> findTop3ByActiveOrderBySalaryDesc(Boolean active); // top 3 activos

    // --- Distinct ---
    List<Employee> findDistinctByLevelIn(List<EmployeeLevel> levels);

    // --- Contadores ---
    long countByActive(Boolean active);

    long countByDepartmentId(Long departmentId);

    long countByLevelAndActive(EmployeeLevel level, Boolean active);

    // --- Exists ---
    boolean existsByEmailAndActive(String email, Boolean active);

    // --- Con paginación y ordenamiento ---
    Page<Employee> findByActive(Boolean active, Pageable pageable);

    Page<Employee> findByDepartmentId(Long departmentId, Pageable pageable);

    Page<Employee> findBySalaryBetween(BigDecimal min, BigDecimal max, Pageable pageable);

    Slice<Employee> findByLevel(EmployeeLevel level, Pageable pageable);

    /*
     * ═══════════════════════════════════════════════════
     * 2. @QUERY — JPQL y SQL nativo
     * ═══════════════════════════════════════════════════
     */

    // JPQL con múltiples condiciones (imposible de expresar solo con el nombre)
    @Query("""
            SELECT e FROM Employee e
            WHERE (:name IS NULL OR
                   LOWER(e.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR
                   LOWER(e.lastName)  LIKE LOWER(CONCAT('%', :name, '%')))
              AND (:active IS NULL OR e.active = :active)
              AND (:minSalary IS NULL OR e.salary >= :minSalary)
            ORDER BY e.lastName, e.firstName
            """)
    List<Employee> searchByNameAndFilters(
            @Param("name") String name,
            @Param("active") Boolean active,
            @Param("minSalary") BigDecimal minSalary);

    // JPQL con JOIN FETCH para evitar N+1 al necesitar el departamento
    @Query("""
            SELECT e FROM Employee e
            LEFT JOIN FETCH e.department d
            WHERE e.active = true
            ORDER BY e.salary DESC
            """)
    List<Employee> findActiveEmployeesWithDepartment();

    // JOIN FETCH de un único empleado con su departamento (para findById en el servicio)
    @Query("""
            SELECT e FROM Employee e
            LEFT JOIN FETCH e.department d
            WHERE e.id = :id
            """)
    Optional<Employee> findByIdWithDepartment(@Param("id") Long id);

    // @Query con paginación explícita
    @Query("SELECT e FROM Employee e WHERE e.active = :active")
    Page<Employee> findByActiveWithPagination(
            @Param("active") Boolean active,
            Pageable pageable);

    // Proyección JPQL: constructor expression (class-based projection) + paginación.
    // countQuery explícito: obligatorio con constructor expressions para paginar.
    @Query(value = """
            SELECT new com.crishof.datajpa.dto.response.EmployeeSummaryDto(
                e.id, e.firstName, e.lastName, e.email, e.salary, e.level, e.active
            )
            FROM Employee e
            WHERE e.active = true
            """,
            countQuery = "SELECT COUNT(e) FROM Employee e WHERE e.active = true")
    Page<EmployeeSummaryDto> findActiveWithPaginationAsDto(Pageable pageable);

    // Proyección JPQL por departamento (class-based projection)
    @Query("""
            SELECT new com.crishof.datajpa.dto.response.EmployeeSummaryDto(
                e.id, e.firstName, e.lastName, e.email, e.salary, e.level, e.active
            )
            FROM Employee e
            WHERE e.department.id = :deptId
            """)
    List<EmployeeSummaryDto> findSummaryByDepartment(@Param("deptId") Long deptId);

    // Interface-based projection: Spring crea un proxy que implementa la interface
    @Query("""
            SELECT e.id as id, e.firstName as firstName, e.lastName as lastName,
                   e.salary as salary, e.level as level,
                   d.name as departmentName
            FROM Employee e LEFT JOIN e.department d
            WHERE e.active = true
            ORDER BY e.salary DESC
            """)
    List<EmployeeSummaryProjection> findActiveSummaries();

    // Estadísticas por departamento (interface-based projection con agregación)
    @Query("""
            SELECT d.name as departmentName,
                   COUNT(e) as employeeCount,
                   AVG(e.salary) as averageSalary,
                   MAX(e.salary) as maxSalary,
                   MIN(e.salary) as minSalary
            FROM Employee e
            RIGHT JOIN e.department d
            GROUP BY d.id, d.name
            ORDER BY AVG(e.salary) DESC
            """)
    List<DepartmentStatsProjection> findDepartmentStats();

    // Native query: SQL puro cuando JPQL no es suficiente
    @Query(value = """
            SELECT e.* FROM employees e
            WHERE e.hire_date >= :fromDate
              AND e.hire_date <= :toDate
              AND e.active = true
            ORDER BY e.hire_date ASC
            """,
            nativeQuery = true)
    List<Employee> findHiredBetween(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate);

    /*
     * @Modifying con clearAutomatically = true:
     * Actualiza registros en batch (sin cargarlos en memoria).
     * clearAutomatically limpia el contexto de persistencia (caché L1)
     * para evitar que Hibernate tenga datos obsoletos tras el UPDATE.
     */
    @Modifying(clearAutomatically = true)
    @Query("UPDATE Employee e SET e.salary = e.salary * :factor WHERE e.department.id = :deptId")
    int applyDepartmentSalaryIncrease(@Param("deptId") Long deptId,
                                      @Param("factor") BigDecimal factor);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Employee e SET e.active = false WHERE e.hireDate < :cutoffDate AND e.active = true")
    int deactivateEmployeesHiredBefore(@Param("cutoffDate") LocalDate cutoffDate);

    // @Modifying DELETE: borra en batch sin cargar entidades
    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM Employee e WHERE e.active = false AND e.department IS NULL")
    int deleteInactiveEmployeesWithoutDepartment();

    /*
     * ═══════════════════════════════════════════════════
     * 3. DYNAMIC PROJECTIONS
     * ═══════════════════════════════════════════════════
     *
     * Spring Data JPA puede retornar diferentes proyecciones del MISMO método
     * pasando el tipo de proyección como parámetro genérico.
     */
    <T> Optional<T> findById(Long id, Class<T> type);

    <T> List<T> findByActive(Boolean active, Class<T> type);

    <T> Page<T> findByDepartmentId(Long departmentId, Class<T> type, Pageable pageable);

    /*
     * ═══════════════════════════════════════════════════
     * 4. @Lock — Bloqueo pesimista
     * ═══════════════════════════════════════════════════
     *
     * PESSIMISTIC_WRITE: SELECT ... FOR UPDATE (bloquea lectura y escritura)
     * PESSIMISTIC_READ:  SELECT ... FOR SHARE (permite leer, no escribir)
     *
     * Alternativa preferida en la mayoría de casos: @Version (optimistic).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Employee e WHERE e.id = :id")
    Optional<Employee> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT e FROM Employee e WHERE e.department.id = :deptId")
    List<Employee> findByDepartmentForRead(@Param("deptId") Long deptId);
}
