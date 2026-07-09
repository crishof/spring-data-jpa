package com.crishof.datajpa.repository;

import com.crishof.datajpa.config.JpaAuditingConfig;
import com.crishof.datajpa.dto.projection.DepartmentStatsProjection;
import com.crishof.datajpa.dto.projection.EmployeeNameProjection;
import com.crishof.datajpa.dto.projection.EmployeeSummaryProjection;
import com.crishof.datajpa.dto.response.EmployeeSummaryDto;
import com.crishof.datajpa.entity.Department;
import com.crishof.datajpa.entity.Employee;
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

import static com.crishof.datajpa.enums.EmployeeLevel.MID;
import static org.assertj.core.api.Assertions.assertThat;

/*
 * Tests de proyecciones: interface-based, class-based, dynamic y con agregación.
 */
@DataJpaTest
@Import(JpaAuditingConfig.class)
@DisplayName("Employee Projections — interface-based y class-based")
class EmployeeProjectionTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void setUp() {
        Department dept = departmentRepository.save(
                new Department("Engineering", null, "Madrid", null));

        employeeRepository.saveAll(List.of(
                buildEmployee("Ana", "García", "ana@p.com", new BigDecimal("80000"), dept),
                buildEmployee("Luis", "López", "luis@p.com", new BigDecimal("65000"), dept),
                buildEmployee("María", "Ruiz", "maria@p.com", new BigDecimal("92000"), null)
        ));
        entityManager.flush();
        entityManager.clear();
    }

    @Nested
    @DisplayName("Interface-based projection")
    class InterfaceProjectionTests {

        @Test
        @DisplayName("findActiveSummaries debe retornar proyecciones con campos correctos")
        void should_return_interface_projection_with_correct_fields() {
            List<EmployeeSummaryProjection> summaries = employeeRepository.findActiveSummaries();

            assertThat(summaries).hasSize(3);

            EmployeeSummaryProjection first = summaries.get(0);
            assertThat(first.getFirstName()).isNotBlank();
            assertThat(first.getLastName()).isNotBlank();
            assertThat(first.getSalary()).isPositive();
        }

        @Test
        @DisplayName("getFullName() del default method debe concatenar nombre y apellido")
        void should_compute_full_name_via_default_method() {
            List<EmployeeSummaryProjection> summaries = employeeRepository.findActiveSummaries();

            summaries.forEach(s ->
                    assertThat(s.getFullName())
                            .contains(s.getFirstName())
                            .contains(s.getLastName())
            );
        }

        @Test
        @DisplayName("isSenior() default method debe ser true para salarios > 75k")
        void should_identify_senior_by_salary() {
            List<EmployeeSummaryProjection> summaries = employeeRepository.findActiveSummaries();

            long seniors = summaries.stream()
                    .filter(EmployeeSummaryProjection::isSenior)
                    .count();
            // Ana(80k) y María(92k) son senior
            assertThat(seniors).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("Dynamic Projections")
    class DynamicProjectionTests {

        @Test
        @DisplayName("findById con Class<EmployeeSummaryDto> debe retornar class projection")
        void should_return_class_projection_dynamically() {
            Long id = employeeRepository.findByEmail("ana@p.com")
                    .orElseThrow().getId();

            Optional<EmployeeSummaryDto> result =
                    employeeRepository.findById(id, EmployeeSummaryDto.class);

            assertThat(result).isPresent();
            assertThat(result.get().email()).isEqualTo("ana@p.com");
            assertThat(result.get().salary()).isEqualByComparingTo(new BigDecimal("80000"));
        }

        @Test
        @DisplayName("findById con Class<EmployeeNameProjection> debe retornar solo nombre")
        void should_return_name_only_projection_dynamically() {
            Long id = employeeRepository.findByEmail("luis@p.com")
                    .orElseThrow().getId();

            Optional<EmployeeNameProjection> result =
                    employeeRepository.findById(id, EmployeeNameProjection.class);

            assertThat(result).isPresent();
            assertThat(result.get().getFirstName()).isEqualTo("Luis");
            assertThat(result.get().getFullName()).isEqualTo("Luis López");
        }
    }

    @Nested
    @DisplayName("findDepartmentStats — proyección con agregación")
    class AggregationProjectionTests {

        @Test
        @DisplayName("findDepartmentStats debe retornar estadísticas por departamento")
        void should_return_department_statistics() {
            List<DepartmentStatsProjection> stats =
                    employeeRepository.findDepartmentStats();

            assertThat(stats).isNotEmpty();

            DepartmentStatsProjection engStats = stats.stream()
                    .filter(s -> "Engineering".equals(s.getDepartmentName()))
                    .findFirst().orElseThrow();

            assertThat(engStats.getEmployeeCount()).isEqualTo(2);
            assertThat(engStats.getMaxSalary())
                    .isEqualByComparingTo(new BigDecimal("80000"));
            assertThat(engStats.getMinSalary())
                    .isEqualByComparingTo(new BigDecimal("65000"));
        }
    }

    private Employee buildEmployee(String fn, String ln, String email,
                                   BigDecimal salary, Department dept) {
        Employee e = new Employee(fn, ln, email, salary, MID, LocalDate.of(2021, 3, 1));
        e.setDepartment(dept);
        return e;
    }
}
