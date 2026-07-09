package com.crishof.datajpa.service.impl;

import com.crishof.datajpa.dto.projection.EmployeeSummaryProjection;
import com.crishof.datajpa.dto.projection.EmployeeSummaryProjectionImpl;
import com.crishof.datajpa.dto.request.EmployeeRequest;
import com.crishof.datajpa.dto.response.EmployeeDto;
import com.crishof.datajpa.dto.response.EmployeeSummaryDto;
import com.crishof.datajpa.dto.response.PagedResponseDto;
import com.crishof.datajpa.entity.Department;
import com.crishof.datajpa.entity.Employee;
import com.crishof.datajpa.exception.DuplicateEmailException;
import com.crishof.datajpa.exception.EntityNotFoundException;
import com.crishof.datajpa.repository.DepartmentRepository;
import com.crishof.datajpa.repository.EmployeeRepository;
import com.crishof.datajpa.service.EmployeeService;
import com.crishof.datajpa.specification.EmployeeFilter;
import com.crishof.datajpa.specification.EmployeeSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/*
 * Servicio con demostración exhaustiva de @Transactional.
 *
 * Principios:
 * - @Transactional(readOnly = true) en la clase: optimización para queries
 * - @Transactional (readOnly = false) en métodos de escritura: override
 * - Los repositorios Spring Data ya tienen @Transactional internamente,
 *   pero definirlo en el servicio nos da control sobre la propagación.
 */
@Service
@Transactional(readOnly = true)  // por defecto: transacciones de solo lectura
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    /*
     * @Transactional (sin readOnly): override del comportamiento de clase.
     * Permite escrituras en esta transacción específica.
     */
    @Override
    @Transactional
    public EmployeeDto create(EmployeeRequest request) {
        if (employeeRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }

        Department department = resolveDepartment(request.departmentId());

        Employee employee = new Employee(
                request.firstName(), request.lastName(), request.email(),
                request.salary(), request.level(), request.hireDate()
        );
        employee.setDepartment(department);
        employee.setRemote(request.remote() != null ? request.remote() : false);

        Employee saved = employeeRepository.save(employee);
        return toDto(saved);
    }

    @Override
    public EmployeeDto findById(Long id) {
        // JOIN FETCH del departamento: evita LazyInitializationException con open-in-view=false
        Employee employee = employeeRepository.findByIdWithDepartment(id)
                .orElseThrow(() -> new EntityNotFoundException("Employee", "id", id));
        return toDto(employee);
    }

    @Override
    @Transactional
    public EmployeeDto update(Long id, EmployeeRequest request) {
        Employee employee = employeeRepository.findByIdWithDepartment(id)
                .orElseThrow(() -> new EntityNotFoundException("Employee", "id", id));

        // Si cambia el email, verificar que no colisione con otro empleado
        if (!employee.getEmail().equals(request.email())
                && employeeRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }

        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setSalary(request.salary());
        employee.setLevel(request.level());
        employee.setHireDate(request.hireDate());
        employee.setRemote(request.remote() != null ? request.remote() : employee.getRemote());
        employee.setDepartment(resolveDepartment(request.departmentId()));

        // Dentro de la transacción, el dirty checking persiste los cambios sin save() explícito
        return toDto(employee);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new EntityNotFoundException("Employee", "id", id);
        }
        employeeRepository.deleteById(id);
    }

    @Override
    public PagedResponseDto<EmployeeSummaryDto> findAll(int page, int size, String sortBy,
                                                        String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<EmployeeSummaryDto> result = employeeRepository
                .findActiveWithPaginationAsDto(pageable);

        return PagedResponseDto.from(result);
    }

    @Override
    public PagedResponseDto<EmployeeSummaryProjection> searchWithSpecification(
            EmployeeFilter filter, int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("salary").descending());

        // Usar la Specification compuesta desde el filtro
        Specification<Employee> spec = EmployeeSpecification.fromFilter(filter);
        Page<Employee> employees = employeeRepository.findAll(spec, pageable);

        // Convertir a proyección manualmente
        // (las Specifications no soportan proyecciones directas en Boot 4)
        Page<EmployeeSummaryProjection> projected = employees.map(EmployeeSummaryProjectionImpl::new);

        return PagedResponseDto.from(projected);
    }

    /*
     * Demostración de @Transactional(rollbackFor):
     * Por defecto @Transactional hace rollback SOLO con RuntimeException.
     * Con rollbackFor = Exception.class también hace rollback con checked exceptions.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transferDepartment(Long employeeId, Long newDepartmentId) throws Exception {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee", "id", employeeId));

        Department newDepartment = departmentRepository.findById(newDepartmentId)
                .orElseThrow(() -> new Exception("Departamento no encontrado: " + newDepartmentId));
        // Exception es checked → rollback solo porque rollbackFor = Exception.class

        employee.setDepartment(newDepartment);
        employeeRepository.save(employee);
    }

    // Resuelve el departamento por id (o null si no se especifica)
    private Department resolveDepartment(Long departmentId) {
        if (departmentId == null) {
            return null;
        }
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new EntityNotFoundException("Department", "id", departmentId));
    }

    // Mapear entidad → DTO manualmente (sin MapStruct para mantener el foco en JPA)
    private EmployeeDto toDto(Employee e) {
        return new EmployeeDto(
                e.getId(), e.getFirstName(), e.getLastName(), e.getEmail(),
                e.getSalary(), e.getLevel(), e.getHireDate(), e.getActive(), e.getRemote(),
                e.getDepartment() != null ? e.getDepartment().getName() : null,
                e.getCreatedBy(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }
}
