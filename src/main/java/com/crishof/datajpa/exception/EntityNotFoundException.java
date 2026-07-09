package com.crishof.datajpa.exception;

/*
 * Excepción de dominio: entidad no encontrada.
 * Se define propia (en lugar de jakarta.persistence.EntityNotFoundException)
 * para tener un mensaje uniforme y un manejo específico en el GlobalExceptionHandler.
 */
public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(String entity, String field, Object value) {
        super("%s no encontrado con %s = %s".formatted(entity, field, value));
    }
}
