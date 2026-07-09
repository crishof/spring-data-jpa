package com.crishof.datajpa.repository;

import com.crishof.datajpa.entity.Employee;
import com.crishof.datajpa.enums.EmployeeLevel;
import com.crishof.datajpa.specification.EmployeeFilter;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;

/*
 * Interface para métodos personalizados que no se pueden expresar
 * con derived queries ni con @Query de forma limpia.
 *
 * Patrón Custom Repository de Spring Data:
 * 1. Definir la interface EmployeeRepositoryCustom
 * 2. Implementar en EmployeeRepositoryCustomImpl (nombre obligatorio con sufijo "Impl")
 * 3. EmployeeRepository extiende AMBAS interfaces
 * 4. Spring Data detecta la implementación automáticamente por el sufijo "Impl"
 *
 * Útil para: Criteria API compleja, queries con lógica condicional elaborada,
 * integración con APIs de terceros, o cualquier cosa que @Query no cubra bien.
 */
public interface EmployeeRepositoryCustom {

    List<Employee> findByComplexFilter(EmployeeFilter filter);

    Map<EmployeeLevel, DoubleSummaryStatistics> getSalaryStatsByLevel();

    List<Employee> findTopEarnersByDepartment(int topN);
}
