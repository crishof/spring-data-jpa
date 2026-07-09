package com.crishof.datajpa.service;

import com.crishof.datajpa.dto.request.EmployeeRequest;
import com.crishof.datajpa.dto.response.EmployeeDto;
import com.crishof.datajpa.entity.Department;
import com.crishof.datajpa.entity.Employee;
import com.crishof.datajpa.exception.DuplicateEmailException;
import com.crishof.datajpa.exception.EntityNotFoundException;
import com.crishof.datajpa.repository.DepartmentRepository;
import com.crishof.datajpa.repository.EmployeeRepository;
import com.crishof.datajpa.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static com.crishof.datajpa.enums.EmployeeLevel.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/*
 * Tests unitarios del servicio con Mockito puro (sin contexto de Spring).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeService — Tests unitarios con Mockito")
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    @Nested
    @DisplayName("create()")
    class CreateTests {

        @Test
        @DisplayName("Debe crear empleado cuando el email no está en uso")
        void should_create_employee_when_email_is_unique() {
            EmployeeRequest request = new EmployeeRequest(
                    "Ana", "García", "ana@test.com",
                    new BigDecimal("75000"), MID, LocalDate.of(2022, 1, 15),
                    1L, false
            );

            Department dept = new Department("Engineering", null, null, null);
            Employee saved = new Employee("Ana", "García", "ana@test.com",
                    new BigDecimal("75000"), MID, LocalDate.of(2022, 1, 15));

            when(employeeRepository.existsByEmail("ana@test.com")).thenReturn(false);
            when(departmentRepository.findById(1L)).thenReturn(Optional.of(dept));
            when(employeeRepository.save(any(Employee.class))).thenReturn(saved);

            EmployeeDto result = employeeService.create(request);

            assertThat(result).isNotNull();
            verify(employeeRepository).save(any(Employee.class));
        }

        @Test
        @DisplayName("Debe lanzar DuplicateEmailException cuando el email ya existe")
        void should_throw_when_email_already_exists() {
            EmployeeRequest request = new EmployeeRequest(
                    "Luis", "López", "dup@test.com",
                    new BigDecimal("60000"), JUNIOR, LocalDate.now(), null, false
            );

            when(employeeRepository.existsByEmail("dup@test.com")).thenReturn(true);

            assertThatThrownBy(() -> employeeService.create(request))
                    .isInstanceOf(DuplicateEmailException.class);

            verify(employeeRepository, never()).save(any());
        }

        @Test
        @DisplayName("Debe lanzar EntityNotFoundException cuando el departamento no existe")
        void should_throw_when_department_not_found() {
            EmployeeRequest request = new EmployeeRequest(
                    "María", "Ruiz", "maria@test.com",
                    new BigDecimal("80000"), SENIOR, LocalDate.now(), 999L, false
            );

            when(employeeRepository.existsByEmail(any())).thenReturn(false);
            when(departmentRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.create(request))
                    .isInstanceOf(EntityNotFoundException.class);
        }
    }
}
