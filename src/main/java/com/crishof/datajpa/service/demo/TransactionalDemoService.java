package com.crishof.datajpa.service.demo;

import com.crishof.datajpa.entity.Employee;
import com.crishof.datajpa.exception.EntityNotFoundException;
import com.crishof.datajpa.repository.EmployeeRepository;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/*
 * Demostración completa de @Transactional: propagación e isolation.
 *
 * Los métodos están diseñados para ser llamados desde un controller
 * y observar el comportamiento en los logs de Hibernate.
 */
@Service
public class TransactionalDemoService {

    private final EmployeeRepository employeeRepository;
    private final ApplicationContext context;

    public TransactionalDemoService(EmployeeRepository employeeRepository,
                                    ApplicationContext context) {
        this.employeeRepository = employeeRepository;
        // Guardamos el ApplicationContext para poder obtener el proxy de este bean
        // en llamadas internas. Sin pasar por el proxy, @Transactional se ignora
        // (el AOP proxy se bypasea al invocar this.metodo() directamente).
        this.context = context;
    }

    // Devuelve el proxy AOP de este mismo servicio (para respetar @Transactional interno)
    private TransactionalDemoService self() {
        return context.getBean(TransactionalDemoService.class);
    }

    /*
     * PROPAGATION.REQUIRED (DEFAULT):
     * - Si hay transacción activa: se une a ella
     * - Si no hay transacción: crea una nueva
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public String demonstrateRequired() {
        long count = employeeRepository.count();
        return "REQUIRED: " + count + " empleados (en la misma transacción)";
    }

    /*
     * PROPAGATION.REQUIRES_NEW:
     * - SIEMPRE crea una nueva transacción
     * - SUSPENDE la transacción actual si existe
     *
     * Caso de uso: logging de auditoría que debe persistir incluso si
     * la transacción principal hace rollback.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public String demonstrateRequiresNew() {
        long count = employeeRepository.countByActive(true);
        return "REQUIRES_NEW: " + count + " empleados activos (transacción nueva e independiente)";
    }

    /*
     * PROPAGATION.NEVER:
     * - Lanza IllegalTransactionStateException si hay una transacción activa
     * - Ejecuta sin transacción si no hay ninguna activa
     */
    @Transactional(propagation = Propagation.NEVER)
    public String demonstrateNever() {
        return "NEVER: ejecutado fuera de transacción";
    }

    /*
     * PROPAGATION.SUPPORTS:
     * - Si hay transacción: se une a ella
     * - Si no hay transacción: ejecuta sin transacción
     */
    @Transactional(propagation = Propagation.SUPPORTS)
    public long demonstrateSupports() {
        return employeeRepository.count();
    }

    /*
     * PROPAGATION.NOT_SUPPORTED:
     * - SUSPENDE la transacción actual si existe
     * - Ejecuta sin transacción
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public long demonstrateNotSupported() {
        return employeeRepository.count();
    }

    /*
     * PROPAGATION.MANDATORY:
     * - REQUIERE que haya una transacción activa
     * - Lanza IllegalTransactionStateException si no hay transacción
     *
     * Para que funcione debe llamarse dentro de una transacción existente:
     * demonstrateMandatoryWrapper() abre la transacción y, a través del proxy
     * (self()), invoca el método MANDATORY.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public String demonstrateMandatory() {
        return "MANDATORY: solo funciona dentro de otra transacción";
    }

    // Wrapper transaccional que invoca demonstrateMandatory a través del proxy
    @Transactional
    public String demonstrateMandatoryWrapper() {
        return self().demonstrateMandatory();
    }

    /*
     * ISOLATION LEVELS (ver README para el detalle de cada uno).
     * SERIALIZABLE: máxima consistencia, mínima concurrencia.
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public long countWithSerializableIsolation() {
        return employeeRepository.countByActive(true);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, readOnly = true)
    public long countWithReadCommittedIsolation() {
        return employeeRepository.count();
    }

    /*
     * TIMEOUT + readOnly: rollback automático si la transacción tarda más de N segundos.
     * readOnly = true es una hint de optimización (Hibernate evita dirty checking).
     */
    @Transactional(readOnly = true, timeout = 5)
    public List<Employee> findAllWithTimeout() {
        return employeeRepository.findAll();
    }

    /*
     * rollbackFor y noRollbackFor:
     * Por defecto, @Transactional hace rollback SOLO con RuntimeException.
     * rollbackFor = Exception.class → rollback con ANY excepción (incluyendo checked)
     * noRollbackFor = EntityNotFoundException.class → NO rollback para ese tipo
     */
    @Transactional(
            rollbackFor = Exception.class,
            noRollbackFor = EntityNotFoundException.class
    )
    public void demonstrateRollbackConfig(boolean forceError) throws Exception {
        if (forceError) {
            throw new Exception("Error de negocio: transacción con rollback");
        }
    }
}
