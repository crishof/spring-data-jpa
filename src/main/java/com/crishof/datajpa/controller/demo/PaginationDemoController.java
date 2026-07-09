package com.crishof.datajpa.controller.demo;

import com.crishof.datajpa.dto.response.PagedResponseDto;
import com.crishof.datajpa.entity.Employee;
import com.crishof.datajpa.enums.EmployeeLevel;
import com.crishof.datajpa.service.demo.PaginationDemoService;
import org.springframework.data.domain.Slice;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/*
 * Demo de paginación: Page<T>, Slice<T>, Sort simple/compuesto/dinámico.
 * Devolvemos PagedResponseDto en lugar de Page<T> directo: serializar la
 * clase interna PageImpl es inestable en Boot 4 (produce warnings).
 */
@RestController
@RequestMapping("/api/demo/pagination")
public class PaginationDemoController {

    private final PaginationDemoService service;

    public PaginationDemoController(PaginationDemoService service) {
        this.service = service;
    }

    @GetMapping("/page")
    public PagedResponseDto<Employee> page(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return PagedResponseDto.from(service.getPage(page, size));
    }

    @GetMapping("/sorted")
    public PagedResponseDto<Employee> sorted(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "salary") String sortBy,
            @RequestParam(defaultValue = "false") boolean asc) {
        return PagedResponseDto.from(service.getPageWithDynamicSort(page, size, sortBy, asc));
    }

    @GetMapping("/slice")
    public Map<String, Object> slice(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size,
            @RequestParam(defaultValue = "MID") EmployeeLevel level) {
        Slice<Employee> slice = service.getSlice(page, size, level);
        // Slice NO tiene total: solo contenido y si hay siguiente
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("content", slice.getContent());
        body.put("numberOfElements", slice.getNumberOfElements());
        body.put("hasNext", slice.hasNext());
        body.put("hasPrevious", slice.hasPrevious());
        return body;
    }

    @GetMapping("/metadata")
    public Map<String, Object> metadata(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return service.getPageMetadata(page, size);
    }
}
