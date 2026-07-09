package com.crishof.datajpa.repository;

import com.crishof.datajpa.config.JpaAuditingConfig;
import com.crishof.datajpa.entity.Department;
import com.crishof.datajpa.entity.Employee;
import com.crishof.datajpa.enums.EmployeeLevel;
import com.crishof.datajpa.specification.EmployeeFilter;
import com.crishof.datajpa.specification.EmployeeSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static com.crishof.datajpa.enums.EmployeeLevel.*;
import static org.assertj.core.api.Assertions.assertThat;

/*
 * Tests de Specifications sobre H2: individuales y combinadas con .and().
 */
@DataJpaTest
@Import(JpaAuditingConfig.class)
@DisplayName("EmployeeSpecification — Tests con H2")
class EmployeeSpecificationTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void setUp() {
        Department eng = departmentRepository.save(
                new Department("Engineering", null, "Madrid", null));

        employeeRepository.saveAll(List.of(
                createEmployee("Alice", "Smith", "alice@s.com", new BigDecimal("90000"), SENIOR, eng, true, true),
                createEmployee("Bob", "Jones", "bob@s.com", new BigDecimal("55000"), JUNIOR, eng, true, false),
                createEmployee("Carol", "Taylor", "carol@s.com", new BigDecimal("78000"), MID, null, true, true),
                createEmployee("David", "Brown", "david@s.com", new BigDecimal("65000"), MID, eng, false, false),
                createEmployee("Emma", "Wilson", "emma@s.com", new BigDecimal("95000"), LEAD, null, true, true)
        ));
        entityManager.flush();
        entityManager.clear();
    }

    @Nested
    @DisplayName("Specifications individuales")
    class IndividualSpecTests {

        @Test
        @DisplayName("isActive debe retornar solo empleados activos")
        void should_return_only_active_employees() {
            List<Employee> result = employeeRepository
                    .findAll(EmployeeSpecification.isActive());

            assertThat(result).hasSize(4); // David tiene active=false
            assertThat(result.stream().map(Employee::getEmail))
                    .doesNotContain("david@s.com");
        }

        @Test
        @DisplayName("hasSalaryGreaterThan debe filtrar por salario mínimo")
        void should_filter_by_minimum_salary() {
            Specification<Employee> spec =
                    EmployeeSpecification.hasSalaryGreaterThan(new BigDecimal("80000"));

            List<Employee> result = employeeRepository.findAll(spec);

            assertThat(result).hasSize(2); // Alice(90k) y Emma(95k)
            assertThat(result).allMatch(e ->
                    e.getSalary().compareTo(new BigDecimal("80000")) >= 0);
        }

        @Test
        @DisplayName("nameContains debe buscar en firstName y lastName")
        void should_search_in_both_name_fields() {
            Specification<Employee> spec =
                    EmployeeSpecification.nameContains("on"); // Jones + Wilson (comparten "on")

            List<Employee> result = employeeRepository.findAll(spec);

            assertThat(result).hasSize(2);
            assertThat(result.stream().map(Employee::getEmail))
                    .containsExactlyInAnyOrder("bob@s.com", "emma@s.com");
        }
    }

    @Nested
    @DisplayName("Specifications combinadas con .and() y .or()")
    class CombinedSpecTests {

        @Test
        @DisplayName("and() debe filtrar por ambas condiciones")
        void should_filter_by_both_conditions() {
            Specification<Employee> spec =
                    EmployeeSpecification.isActive()
                            .and(EmployeeSpecification.isRemote(true));

            List<Employee> result = employeeRepository.findAll(spec);

            assertThat(result).hasSize(3); // Alice, Carol, Emma (activos + remotos)
            assertThat(result).allMatch(e -> e.getActive() && e.getRemote());
        }

        @Test
        @DisplayName("Spec combinada desde EmployeeFilter debe aplicar todos los filtros")
        void should_apply_all_filters_from_filter_object() {
            EmployeeFilter filter = new EmployeeFilter(
                    null,                         // firstName
                    new BigDecimal("70000"),      // minSalary
                    null,                         // maxSalary
                    null,                         // levels
                    null,                         // departmentId
                    null,                         // hiredAfter
                    null,                         // hiredBefore
                    true,                         // remote
                    null                          // limit
            );

            Specification<Employee> spec = EmployeeSpecification.fromFilter(filter);
            List<Employee> result = employeeRepository.findAll(spec);

            // Activos + salary >= 70k + remote = true → Alice(90k), Carol(78k), Emma(95k)
            assertThat(result).hasSize(3);
            assertThat(result).allMatch(e ->
                    e.getActive() &&
                            e.getSalary().compareTo(new BigDecimal("70000")) >= 0 &&
                            e.getRemote());
        }

        @Test
        @DisplayName("Specification con paginación debe retornar Page correcto")
        void should_work_with_pagination() {
            Specification<Employee> spec = EmployeeSpecification.isActive();
            Pageable pageable = PageRequest.of(0, 2, Sort.by("salary").descending());

            Page<Employee> page = employeeRepository.findAll(spec, pageable);

            assertThat(page.getTotalElements()).isEqualTo(4); // 4 activos
            assertThat(page.getContent()).hasSize(2);         // página de 2
            assertThat(page.getContent().get(0).getSalary())  // primero el más alto
                    .isGreaterThan(page.getContent().get(1).getSalary());
        }
    }

    private Employee createEmployee(String firstName, String lastName, String email,
                                    BigDecimal salary, EmployeeLevel level,
                                    Department dept, Boolean active, Boolean remote) {
        Employee e = new Employee(firstName, lastName, email, salary, level,
                LocalDate.of(2021, 6, 1));
        e.setDepartment(dept);
        e.setActive(active);
        e.setRemote(remote);
        return e;
    }
}
