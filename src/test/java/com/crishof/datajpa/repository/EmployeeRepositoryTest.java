package com.crishof.datajpa.repository;

import com.crishof.datajpa.config.JpaAuditingConfig;
import com.crishof.datajpa.entity.Department;
import com.crishof.datajpa.entity.Employee;
import com.crishof.datajpa.enums.EmployeeLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.crishof.datajpa.enums.EmployeeLevel.*;
import static org.assertj.core.api.Assertions.assertThat;

/*
 * Tests de derived queries y @Query con base de datos H2 en memoria.
 *
 * CORRECCIÓN Spring Boot 4:
 * - @DataJpaTest se importa desde org.springframework.boot.data.jpa.test.autoconfigure
 * - TestEntityManager desde org.springframework.boot.jpa.test.autoconfigure
 * - @Import(JpaAuditingConfig.class): el slice no carga @EnableJpaAuditing por sí solo
 */
@DataJpaTest
@Import(JpaAuditingConfig.class)
@DisplayName("EmployeeRepository — Derived Queries con H2")
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Department engineering;
    private Department product;

    @BeforeEach
    void setUp() {
        engineering = departmentRepository.save(
                new Department("Engineering", "Desarrollo", "Madrid", new BigDecimal("500000")));
        product = departmentRepository.save(
                new Department("Product", "Producto", "Barcelona", new BigDecimal("300000")));

        List<Employee> employees = List.of(
                createEmployee("Alice", "Johnson", "alice@t.com", new BigDecimal("85000"), SENIOR, engineering, true, true),
                createEmployee("Bob", "Smith", "bob@t.com", new BigDecimal("55000"), JUNIOR, engineering, true, false),
                createEmployee("Carol", "Williams", "carol@t.com", new BigDecimal("95000"), LEAD, engineering, true, true),
                createEmployee("David", "Brown", "david@t.com", new BigDecimal("68000"), MID, product, true, false),
                createEmployee("Emma", "Davis", "emma@t.com", new BigDecimal("72000"), MID, product, false, true),
                createEmployee("Frank", "Miller", "frank@t.com", new BigDecimal("48000"), JUNIOR, null, true, false)
        );
        employeeRepository.saveAll(employees);
        entityManager.flush();
        entityManager.clear();
    }

    @Nested
    @DisplayName("Derived queries simples")
    class SimpleDerivedQueriesTests {

        @Test
        @DisplayName("findByEmail debe encontrar el empleado con ese email exacto")
        void should_find_employee_by_email() {
            Optional<Employee> result = employeeRepository.findByEmail("alice@t.com");
            assertThat(result).isPresent();
            assertThat(result.get().getFirstName()).isEqualTo("Alice");
        }

        @Test
        @DisplayName("existsByEmail debe retornar true para email existente")
        void should_return_true_for_existing_email() {
            assertThat(employeeRepository.existsByEmail("bob@t.com")).isTrue();
            assertThat(employeeRepository.existsByEmail("no-existe@t.com")).isFalse();
        }

        @Test
        @DisplayName("findByActive debe retornar solo los activos")
        void should_return_active_employees_only() {
            List<Employee> actives = employeeRepository.findByActive(true);
            assertThat(actives).allMatch(Employee::getActive);
            assertThat(actives.stream().map(Employee::getEmail))
                    .doesNotContain("emma@t.com");
        }

        @Test
        @DisplayName("findByLevel debe retornar solo los del nivel especificado")
        void should_return_employees_by_level() {
            List<Employee> seniors = employeeRepository.findByLevel(SENIOR);
            assertThat(seniors).hasSize(1);
            assertThat(seniors.get(0).getFirstName()).isEqualTo("Alice");
        }

        @Test
        @DisplayName("findByDepartmentIsNull debe retornar empleados sin departamento")
        void should_return_employees_without_department() {
            List<Employee> noDept = employeeRepository.findByDepartmentIsNull();
            assertThat(noDept).hasSize(1);
            assertThat(noDept.get(0).getEmail()).isEqualTo("frank@t.com");
        }
    }

    @Nested
    @DisplayName("Derived queries de comparación numérica")
    class NumericalComparisonTests {

        @Test
        @DisplayName("findBySalaryGreaterThan debe retornar empleados con salario superior")
        void should_return_employees_with_salary_above_threshold() {
            List<Employee> result = employeeRepository
                    .findBySalaryGreaterThan(new BigDecimal("70000"));
            // Alice(85k), Carol(95k), Emma(72k)
            assertThat(result).hasSize(3);
            assertThat(result).allMatch(e ->
                    e.getSalary().compareTo(new BigDecimal("70000")) > 0);
        }

        @Test
        @DisplayName("findBySalaryBetween debe retornar empleados en el rango")
        void should_return_employees_in_salary_range() {
            List<Employee> result = employeeRepository
                    .findBySalaryBetween(new BigDecimal("60000"), new BigDecimal("80000"));
            assertThat(result).allMatch(e ->
                    e.getSalary().compareTo(new BigDecimal("60000")) >= 0 &&
                            e.getSalary().compareTo(new BigDecimal("80000")) <= 0);
        }

        @Test
        @DisplayName("findTop5ByOrderBySalaryDesc debe retornar top 5 en orden correcto")
        void should_return_top_5_by_salary_descending() {
            List<Employee> top5 = employeeRepository.findTop5ByOrderBySalaryDesc();
            assertThat(top5).hasSizeLessThanOrEqualTo(5);
            assertThat(top5.get(0).getEmail()).isEqualTo("carol@t.com"); // 95k
            for (int i = 0; i < top5.size() - 1; i++) {
                assertThat(top5.get(i).getSalary())
                        .isGreaterThanOrEqualTo(top5.get(i + 1).getSalary());
            }
        }

        @Test
        @DisplayName("countByActive debe contar correctamente")
        void should_count_by_active_status() {
            long activeCount = employeeRepository.countByActive(true);
            long inactiveCount = employeeRepository.countByActive(false);
            assertThat(activeCount).isEqualTo(5);   // 5 activos en setUp
            assertThat(inactiveCount).isEqualTo(1); // Emma tiene active=false
        }
    }

    @Nested
    @DisplayName("findByLevelIn — colección como parámetro")
    class InOperatorTests {

        @Test
        @DisplayName("findByLevelIn debe retornar empleados de cualquiera de los niveles")
        void should_return_employees_matching_any_level() {
            List<Employee> result = employeeRepository
                    .findByLevelIn(List.of(SENIOR, LEAD));
            assertThat(result).hasSize(2); // Alice (SENIOR) + Carol (LEAD)
            assertThat(result).allMatch(e ->
                    e.getLevel() == SENIOR || e.getLevel() == LEAD);
        }

        @Test
        @DisplayName("findByLevelIn con lista vacía debe retornar lista vacía")
        void should_return_empty_for_empty_levels_list() {
            List<Employee> result = employeeRepository.findByLevelIn(List.of());
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("@Query — JPQL custom")
    class CustomQueryTests {

        @Test
        @DisplayName("searchByNameAndFilters debe filtrar por nombre parcial")
        void should_filter_by_partial_name() {
            List<Employee> result = employeeRepository
                    .searchByNameAndFilters("ali", null, null);
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getFirstName()).isEqualTo("Alice");
        }

        @Test
        @DisplayName("searchByNameAndFilters con todos los filtros null retorna todos")
        void should_return_all_when_filters_are_null() {
            List<Employee> result = employeeRepository
                    .searchByNameAndFilters(null, null, null);
            assertThat(result).hasSize(6);
        }

        @Test
        @DisplayName("@Modifying applyDepartmentSalaryIncrease debe actualizar salarios")
        void should_update_salaries_in_bulk() {
            long deptId = engineering.getId();

            int updated = employeeRepository
                    .applyDepartmentSalaryIncrease(deptId, new BigDecimal("1.10"));
            entityManager.flush();
            entityManager.clear();

            assertThat(updated).isEqualTo(3); // Alice, Bob, Carol en Engineering
            Employee alice = employeeRepository.findByEmail("alice@t.com").orElseThrow();
            assertThat(alice.getSalary()).isEqualByComparingTo(new BigDecimal("93500.00"));
        }
    }

    private Employee createEmployee(String firstName, String lastName, String email,
                                    BigDecimal salary, EmployeeLevel level,
                                    Department dept, Boolean active, Boolean remote) {
        Employee e = new Employee(firstName, lastName, email, salary, level,
                LocalDate.of(2021, 1, 15));
        e.setDepartment(dept);
        e.setActive(active);
        e.setRemote(remote);
        return e;
    }
}
