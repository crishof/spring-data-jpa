package com.crishof.datajpa.dto.projection;

/*
 * Proyección mínima: solo nombre y apellido.
 * Usada con dynamic projections para demostrar flexibilidad.
 */
public interface EmployeeNameProjection {

    String getFirstName();

    String getLastName();

    default String getFullName() {
        return getFirstName() + " " + getLastName();
    }
}
