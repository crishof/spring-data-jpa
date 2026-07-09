package com.crishof.datajpa.exception;

/*
 * Excepción de dominio: email duplicado al crear/actualizar un empleado.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("Ya existe un empleado con el email: " + email);
    }
}
