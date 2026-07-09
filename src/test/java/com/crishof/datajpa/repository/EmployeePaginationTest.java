package com.crishof.datajpa.repository;

import com.crishof.datajpa.config.JpaAuditingConfig;
import com.crishof.datajpa.entity.Employee;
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
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static com.crishof.datajpa.enums.EmployeeLevel.JUNIOR;
import static com.crishof.datajpa.enums.EmployeeLevel.MID;
import static org.assertj.core.api.Assertions.assertThat;

/*
 * Tests de paginación con Page<T> y Slice<T> sobre H2.
 */
@DataJpaTest
@Import(JpaAuditingConfig.class)
@DisplayName("EmployeeRepository — Paginación con H2")
class EmployeePaginationTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void setUp() {
        // 15 empleados para tener múltiples páginas
        for (int i = 1; i <= 15; i++) {
            Employee e = new Employee(
                    "Employee" + i, "Surname" + i, "emp" + i + "@t.com",
                    new BigDecimal(40000 + (i * 1000)),
                    i % 2 == 0 ? MID : JUNIOR,
                    LocalDate.of(2020, 1, i)
            );
            e.setActive(i != 7 && i != 13); // dos inactivos
            employeeRepository.save(e);
        }
        entityManager.flush();
        entityManager.clear();
    }

    @Nested
    @DisplayName("Page<T>")
    class PageTests {

        @Test
        @DisplayName("Primera página debe tener los elementos correctos")
        void should_return_first_page_correctly() {
            Page<Employee> page = employeeRepository.findAll(PageRequest.of(0, 5));

            assertThat(page.getNumber()).isEqualTo(0);
            assertThat(page.getSize()).isEqualTo(5);
            assertThat(page.getNumberOfElements()).isEqualTo(5);
            assertThat(page.getTotalElements()).isEqualTo(15);
            assertThat(page.getTotalPages()).isEqualTo(3);
            assertThat(page.isFirst()).isTrue();
            assertThat(page.isLast()).isFalse();
            assertThat(page.hasNext()).isTrue();
            assertThat(page.hasPrevious()).isFalse();
        }

        @Test
        @DisplayName("Última página puede tener menos elementos que el tamaño de página")
        void should_return_partial_last_page() {
            Page<Employee> page = employeeRepository.findAll(PageRequest.of(2, 5));

            assertThat(page.isLast()).isTrue();
            assertThat(page.getNumberOfElements()).isEqualTo(5);
            assertThat(page.hasNext()).isFalse();
        }

        @Test
        @DisplayName("Paginación con Sort debe devolver elementos ordenados")
        void should_return_sorted_elements() {
            Page<Employee> page = employeeRepository.findAll(
                    PageRequest.of(0, 5, Sort.by("salary").descending()));

            List<BigDecimal> salaries = page.getContent().stream()
                    .map(Employee::getSalary).toList();

            for (int i = 0; i < salaries.size() - 1; i++) {
                assertThat(salaries.get(i)).isGreaterThanOrEqualTo(salaries.get(i + 1));
            }
        }

        @Test
        @DisplayName("findByActive paginado debe retornar solo activos con metadata correcta")
        void should_paginate_filtered_results() {
            Page<Employee> page = employeeRepository.findByActive(true, PageRequest.of(0, 5));

            assertThat(page.getTotalElements()).isEqualTo(13); // 15 - 2 inactivos
            assertThat(page.getContent()).allMatch(Employee::getActive);
        }

        @Test
        @DisplayName("Página fuera de rango debe retornar contenido vacío sin error")
        void should_return_empty_for_out_of_range_page() {
            Page<Employee> page = employeeRepository.findAll(PageRequest.of(100, 5));

            assertThat(page.getContent()).isEmpty();
            assertThat(page.getTotalElements()).isEqualTo(15);
        }
    }

    @Nested
    @DisplayName("Slice<T>")
    class SliceTests {

        @Test
        @DisplayName("Slice debe saber si hay siguiente página sin COUNT total")
        void should_know_if_has_next_without_count() {
            Slice<Employee> slice = employeeRepository.findByLevel(
                    JUNIOR, PageRequest.of(0, 3));

            assertThat(slice.hasNext()).isTrue();
            assertThat(slice.getContent()).hasSize(3);
        }

        @Test
        @DisplayName("Última Slice no debe tener siguiente página")
        void should_not_have_next_on_last_slice() {
            // 8 JUNIORs (índices impares) y página de 20 → no hay siguiente
            Slice<Employee> slice = employeeRepository.findByLevel(
                    JUNIOR, PageRequest.of(0, 20));

            assertThat(slice.hasNext()).isFalse();
        }
    }
}
