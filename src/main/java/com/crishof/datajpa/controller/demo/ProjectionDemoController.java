package com.crishof.datajpa.controller.demo;

import com.crishof.datajpa.dto.projection.EmployeeNameProjection;
import com.crishof.datajpa.dto.projection.EmployeeSummaryProjection;
import com.crishof.datajpa.dto.response.EmployeeSummaryDto;
import com.crishof.datajpa.service.demo.ProjectionDemoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
 * Demo de proyecciones: interface-based, class-based y dynamic.
 */
@RestController
@RequestMapping("/api/demo/projections")
public class ProjectionDemoController {

    private final ProjectionDemoService service;

    public ProjectionDemoController(ProjectionDemoService service) {
        this.service = service;
    }

    @GetMapping("/interface")
    public List<EmployeeSummaryProjection> interfaceProjection() {
        return service.interfaceProjection();
    }

    @GetMapping("/class/{departmentId}")
    public List<EmployeeSummaryDto> classProjection(@PathVariable Long departmentId) {
        return service.classProjection(departmentId);
    }

    @GetMapping("/names")
    public List<EmployeeNameProjection> names() {
        return service.nameProjection();
    }

    @GetMapping("/dynamic-summary")
    public List<EmployeeSummaryDto> dynamicSummary() {
        return service.dynamicSummary();
    }
}
