package com.crishof.datajpa.service;

import com.crishof.datajpa.service.demo.TransactionalDemoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.IllegalTransactionStateException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/*
 * Tests de comportamiento transaccional con contexto completo (@SpringBootTest).
 *
 * Se ejecutan sobre H2 (perfil de test). Verifican la propagación de @Transactional:
 * cada método del servicio de demo expone un tipo distinto de propagación.
 */
@SpringBootTest
@DisplayName("TransactionalDemoService — Propagación con @SpringBootTest")
class TransactionalBehaviorTest {

    @Autowired
    private TransactionalDemoService demoService;

    @Test
    @DisplayName("REQUIRED debe ejecutarse creando una transacción propia")
    void required_should_run_in_its_own_transaction() {
        String result = demoService.demonstrateRequired();
        assertThat(result).startsWith("REQUIRED:");
    }

    @Test
    @DisplayName("REQUIRES_NEW debe ejecutarse en una transacción independiente")
    void requires_new_should_run_in_independent_transaction() {
        String result = demoService.demonstrateRequiresNew();
        assertThat(result).startsWith("REQUIRES_NEW:");
    }

    @Test
    @DisplayName("NEVER debe ejecutarse sin transacción activa")
    void never_should_run_without_transaction() {
        // El test no abre transacción, así que NEVER se ejecuta sin problemas
        String result = demoService.demonstrateNever();
        assertThat(result).isEqualTo("NEVER: ejecutado fuera de transacción");
    }

    @Test
    @DisplayName("MANDATORY debe fallar si no hay transacción activa")
    void mandatory_should_fail_without_active_transaction() {
        // Llamada directa sin transacción → IllegalTransactionStateException
        assertThatThrownBy(() -> demoService.demonstrateMandatory())
                .isInstanceOf(IllegalTransactionStateException.class);
    }

    @Test
    @DisplayName("MANDATORY debe funcionar dentro de una transacción existente (wrapper)")
    void mandatory_should_work_inside_existing_transaction() {
        // El wrapper abre la transacción y llama a MANDATORY a través del proxy
        String result = demoService.demonstrateMandatoryWrapper();
        assertThat(result).startsWith("MANDATORY:");
    }

    @Test
    @DisplayName("SUPPORTS debe ejecutarse con o sin transacción y devolver el conteo")
    void supports_should_return_count() {
        assertThat(demoService.demonstrateSupports()).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("READ_COMMITTED isolation debe devolver el conteo sin error")
    void read_committed_should_return_count() {
        assertThat(demoService.countWithReadCommittedIsolation()).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("SERIALIZABLE isolation debe devolver el conteo de activos sin error")
    void serializable_should_return_active_count() {
        assertThat(demoService.countWithSerializableIsolation()).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("rollbackFor = Exception: sin error no lanza; con error lanza checked exception")
    void rollback_config_behaviour() throws Exception {
        // Sin forzar error: no lanza
        demoService.demonstrateRollbackConfig(false);

        // Forzando error: lanza la checked exception (que provocaría rollback)
        assertThatThrownBy(() -> demoService.demonstrateRollbackConfig(true))
                .isInstanceOf(Exception.class)
                .hasMessageContaining("rollback");
    }
}
