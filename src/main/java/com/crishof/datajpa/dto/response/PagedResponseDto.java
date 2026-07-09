package com.crishof.datajpa.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

/*
 * Wrapper genérico para respuestas paginadas.
 * Convierte org.springframework.data.domain.Page<T> en un DTO estable
 * para la API, evitando serializar directamente la clase interna de Spring Data.
 */
public record PagedResponseDto<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last,
        boolean hasNext,
        boolean hasPrevious
) {
    // Factory method que convierte org.springframework.data.domain.Page<T>
    public static <T> PagedResponseDto<T> from(Page<T> page) {
        return new PagedResponseDto<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast(),
                page.hasNext(),
                page.hasPrevious()
        );
    }
}
