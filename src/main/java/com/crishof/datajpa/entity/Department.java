package com.crishof.datajpa.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/*
 * @Entity simple: un departamento agrupa empleados.
 * Lado inverso (@OneToMany) de la relación @ManyToOne de Employee.
 */
@Entity
@Table(name = "departments")
@EntityListeners(AuditingEntityListener.class)
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 300)
    private String description;

    @Column(length = 100)
    private String location;

    @Column(name = "annual_budget", precision = 15, scale = 2)
    private BigDecimal annualBudget;

    /*
     * Relación inversa de @ManyToOne en Employee.
     * @JsonIgnore obligatorio: impedir serialización circular en Boot 4.
     * FetchType.LAZY: NO cargar todos los empleados al cargar el departamento.
     */
    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    @JsonIgnore  // CORRECCIÓN Boot 4
    private List<Employee> employees = new ArrayList<>();

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Department() {
    }

    public Department(String name, String description, String location, BigDecimal annualBudget) {
        this.name = name;
        this.description = description;
        this.location = location;
        this.annualBudget = annualBudget;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public BigDecimal getAnnualBudget() {
        return annualBudget;
    }

    public void setAnnualBudget(BigDecimal annualBudget) {
        this.annualBudget = annualBudget;
    }

    public List<Employee> getEmployees() {
        return employees;
    }

    public void setEmployees(List<Employee> employees) {
        this.employees = employees;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    // toString() SIN employees (evitar carga de proxies LAZY)
    @Override
    public String toString() {
        return "Department{id=" + id +
                ", name='" + name + '\'' +
                ", location='" + location + '\'' +
                ", annualBudget=" + annualBudget + '}';
    }
}
