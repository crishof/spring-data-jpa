package com.crishof.datajpa.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

/*
 * Configuración de JPA Auditing en clase separada.
 *
 * CORRECCIÓN Spring Boot 4: @EnableJpaAuditing NO debe estar en la clase
 * principal de la aplicación cuando se usan @DataJpaTest, porque el slice
 * no carga la clase principal y fallaría si AuditorAware no está disponible.
 *
 * Solución: poner @EnableJpaAuditing en una clase @Configuration separada
 * e importarla explícitamente en tests con @Import(JpaAuditingConfig.class).
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

    /*
     * AuditorAware provee el "usuario actual" para @CreatedBy y @LastModifiedBy.
     * En producción real se obtendría del SecurityContext (Spring Security).
     * Aquí devolvemos un usuario fijo para el ejemplo académico.
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        // Retorna el usuario que realizó la operación.
        // En producción: SecurityContextHolder.getContext().getAuthentication().getName()
        return () -> Optional.of("sistema");
    }
}
