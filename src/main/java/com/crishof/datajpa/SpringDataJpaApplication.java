package com.crishof.datajpa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
 * Clase principal de la aplicación.
 *
 * NOTA Spring Boot 4: @EnableJpaAuditing NO se coloca aquí, sino en una clase
 * de configuración separada (JpaAuditingConfig). Así los slices @DataJpaTest
 * pueden importarla explícitamente sin cargar toda la aplicación.
 */
@SpringBootApplication
public class SpringDataJpaApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringDataJpaApplication.class, args);
    }
}
