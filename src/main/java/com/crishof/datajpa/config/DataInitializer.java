package com.crishof.datajpa.config;

import com.crishof.datajpa.repository.DepartmentRepository;
import com.crishof.datajpa.repository.EmployeeRepository;
import com.crishof.datajpa.repository.ProjectRepository;
import com.crishof.datajpa.repository.SkillRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/*
 * CommandLineRunner que verifica los datos cargados por Flyway al arrancar.
 *
 * No inserta datos (de eso se encargan las migraciones V1 y V2); solo
 * imprime un resumen para confirmar que el seed se aplicó correctamente.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final ProjectRepository projectRepository;
    private final SkillRepository skillRepository;

    public DataInitializer(EmployeeRepository employeeRepository,
                           DepartmentRepository departmentRepository,
                           ProjectRepository projectRepository,
                           SkillRepository skillRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.projectRepository = projectRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public void run(String... args) {
        // Verificación de los datos cargados por las migraciones Flyway
        log.info("========================================================");
        log.info(" Datos cargados por Flyway:");
        log.info("   Departamentos : {}", departmentRepository.count());
        log.info("   Empleados     : {}", employeeRepository.count());
        log.info("   Proyectos     : {}", projectRepository.count());
        log.info("   Habilidades   : {}", skillRepository.count());
        log.info("   Empleados activos    : {}", employeeRepository.countByActive(true));
        log.info("   Empleados sin depto. : {}", employeeRepository.findByDepartmentIsNull().size());
        log.info("========================================================");
    }
}
