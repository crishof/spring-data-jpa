package com.crishof.datajpa.service.demo;

import com.crishof.datajpa.entity.Employee;
import com.crishof.datajpa.enums.EmployeeLevel;
import com.crishof.datajpa.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

/*
 * Demostración de paginación con Page<T>, Slice<T> y Sort.
 *
 * Page<T> vs Slice<T>:
 * - Page<T>: ejecuta COUNT(*) adicional → conoce el total de elementos
 *   → Usar cuando necesitas mostrar "Página 1 de 10" o barra de navegación
 * - Slice<T>: NO ejecuta COUNT(*) → solo sabe si hay "siguiente página"
 *   → Usar para scroll infinito o "cargar más" (más eficiente)
 */
@Service
@Transactional(readOnly = true)
public class PaginationDemoService {

    private final EmployeeRepository employeeRepository;

    public PaginationDemoService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // Paginación básica con PageRequest (page es 0-indexed)
    public Page<Employee> getPage(int page, int size) {
        return employeeRepository.findAll(PageRequest.of(page, size));
    }

    // Paginación con ordenamiento simple
    public Page<Employee> getPageSortedBySalaryDesc(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("salary").descending());
        return employeeRepository.findAll(pageable);
    }

    // Ordenamiento compuesto: varios campos en orden
    public Page<Employee> getPageWithComplexSort(int page, int size) {
        Sort sort = Sort.by("department.name").ascending()
                .and(Sort.by("salary").descending())
                .and(Sort.by("lastName").ascending());
        return employeeRepository.findAll(PageRequest.of(page, size, sort));
    }

    // Sort dinámico: el cliente elige el campo y la dirección
    public Page<Employee> getPageWithDynamicSort(int page, int size,
                                                 String sortField, boolean ascending) {
        Sort sort = ascending
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();
        return employeeRepository.findAll(PageRequest.of(page, size, sort));
    }

    // Slice: solo sabe si hay página siguiente, sin COUNT total
    public Slice<Employee> getSlice(int page, int size, EmployeeLevel level) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("hireDate").descending());
        return employeeRepository.findByLevel(level, pageable);
    }

    // Combinar derived query + paginación + filtro
    public Page<Employee> getActiveEmployeesByDepartment(Long deptId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size,
                Sort.by("lastName").ascending().and(Sort.by("firstName").ascending()));
        return employeeRepository.findByDepartmentId(deptId, pageable);
    }

    // Extraer toda la metadata útil de un Page<T>
    public Map<String, Object> getPageMetadata(int page, int size) {
        Page<Employee> result = employeeRepository.findAll(PageRequest.of(page, size));

        // LinkedHashMap para preservar el orden de las claves en la respuesta JSON
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("currentPage", result.getNumber());            // página actual (0-indexed)
        metadata.put("pageSize", result.getSize());                 // elementos por página
        metadata.put("totalElements", result.getTotalElements());   // total de empleados
        metadata.put("totalPages", result.getTotalPages());         // total de páginas
        metadata.put("isFirst", result.isFirst());                  // ¿es la primera página?
        metadata.put("isLast", result.isLast());                    // ¿es la última página?
        metadata.put("hasNext", result.hasNext());                  // ¿hay página siguiente?
        metadata.put("hasPrevious", result.hasPrevious());          // ¿hay página anterior?
        metadata.put("numberOfElements", result.getNumberOfElements()); // elementos en esta página
        return metadata;
    }
}
