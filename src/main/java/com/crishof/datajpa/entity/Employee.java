package com.crishof.datajpa.entity;

import com.crishof.datajpa.enums.EmployeeLevel;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/*
 * Entidad central del dominio.
 *
 * NOTA Jackson 3 / Spring Boot 4:
 * @JsonIgnore es OBLIGATORIO en todas las relaciones bidireccionales.
 * Jackson 3 no tiene módulo Hibernate estable, por lo que serializar
 * entidades con proxies LAZY lanza errores. Solución permanente:
 * siempre usar DTOs/proyecciones para las respuestas REST, nunca
 * exponer entidades directamente en los controllers.
 */
@Entity
@Table(name = "employees", indexes = {
        @Index(name = "idx_emp_email", columnList = "email"),
        @Index(name = "idx_emp_dept", columnList = "department_id"),
        @Index(name = "idx_emp_salary", columnList = "salary"),
        @Index(name = "idx_emp_active", columnList = "active"),
        @Index(name = "idx_emp_hire_date", columnList = "hire_date")
})
@EntityListeners(AuditingEntityListener.class)
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal salary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EmployeeLevel level = EmployeeLevel.JUNIOR;

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(nullable = false)
    private Boolean remote = false;

    /*
     * @ManyToOne LAZY: cargar el departamento solo cuando se accede.
     * Un empleado pertenece a un departamento (o a ninguno → nullable).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    @JsonIgnore  // CORRECCIÓN Boot 4: evitar serialización de proxy LAZY
    private Department department;

    /*
     * @ManyToMany con tabla de unión employee_skills.
     * Usamos @ElementCollection + @Embeddable para guardar el campo
     * 'proficiency' adicional en la tabla de unión.
     *
     * Alternativa más simple sin campo extra: @ManyToMany directo.
     * Aquí usamos @ElementCollection para demostrar el patrón con datos extra.
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "employee_skills",
            joinColumns = @JoinColumn(name = "employee_id")
    )
    @JsonIgnore  // CORRECCIÓN Boot 4
    private List<EmployeeSkill> skills = new ArrayList<>();

    /*
     * @ManyToMany con Projects a través de employee_projects.
     * La tabla de unión tiene un campo 'role' pero lo tratamos como dato simple
     * (no lo mapeamos aquí: para eso se usaría una entidad intermedia).
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "employee_projects",
            joinColumns = @JoinColumn(name = "employee_id"),
            inverseJoinColumns = @JoinColumn(name = "project_id")
    )
    @JsonIgnore  // CORRECCIÓN Boot 4
    private List<Project> projects = new ArrayList<>();

    // Auditoría: quién creó y modificó el registro
    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private String createdBy;

    @LastModifiedBy
    @Column(name = "modified_by")
    private String modifiedBy;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Constructor vacío requerido por JPA
    protected Employee() {
    }

    // Constructor para crear empleados en código
    public Employee(String firstName, String lastName, String email,
                    BigDecimal salary, EmployeeLevel level, LocalDate hireDate) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.salary = salary;
        this.level = level;
        this.hireDate = hireDate;
        this.active = true;
        this.remote = false;
    }

    // Método de conveniencia: nombre completo
    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Método de conveniencia: es senior (salario > 75.000)
    public boolean isSenior() {
        return salary != null && salary.compareTo(new BigDecimal("75000")) > 0;
    }

    // --- Getters y setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public EmployeeLevel getLevel() {
        return level;
    }

    public void setLevel(EmployeeLevel level) {
        this.level = level;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Boolean getRemote() {
        return remote;
    }

    public void setRemote(Boolean remote) {
        this.remote = remote;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public List<EmployeeSkill> getSkills() {
        return skills;
    }

    public void setSkills(List<EmployeeSkill> skills) {
        this.skills = skills;
    }

    public List<Project> getProjects() {
        return projects;
    }

    public void setProjects(List<Project> projects) {
        this.projects = projects;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public String getModifiedBy() {
        return modifiedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    // toString() SIN relaciones (evitar loops y carga de proxies LAZY)
    @Override
    public String toString() {
        return "Employee{id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", salary=" + salary +
                ", level=" + level +
                ", active=" + active +
                ", remote=" + remote + '}';
    }
}
