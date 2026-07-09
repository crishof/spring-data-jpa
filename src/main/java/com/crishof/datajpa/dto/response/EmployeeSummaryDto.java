package com.crishof.datajpa.dto.response;

import com.crishof.datajpa.enums.EmployeeLevel;

import java.math.BigDecimal;

/*
 * Class-based projection (record): Spring Data JPA llama al constructor
 * con los valores de la query en el MISMO ORDEN que los parámetros.
 *
 * En la query JPQL se usa la sintaxis "new com.crishof...EmployeeSummaryDto(...)".
 * El record necesita un constructor con los tipos exactos que retorna la query.
 *
 * Ventajas vs interface-based:
 * - Tipo real (no proxy): mejor rendimiento en listas grandes
 * - Inmutable por naturaleza del record
 * - Fácil de serializar con Jackson
 *
 * Desventajas:
 * - Más verbose (necesita sintaxis "new" en JPQL)
 * - El orden de los parámetros debe coincidir exactamente con la query
 */
public record EmployeeSummaryDto(
        Long id,
        String firstName,
        String lastName,
        String email,
        BigDecimal salary,
        EmployeeLevel level,
        Boolean active
) {
    // Método de conveniencia
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
