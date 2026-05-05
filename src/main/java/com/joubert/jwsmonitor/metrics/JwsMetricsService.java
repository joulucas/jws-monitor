package com.joubert.jwsmonitor.metrics;

import com.joubert.jwsmonitor.model.ValidationEvent.ValidationStatus;
import io.micrometer.core.instrument.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Registra métricas customizadas no Micrometer.
 * Estas métricas ficam acessíveis via:
 *   - /actuator/metrics/jws.*
 *   - /actuator/prometheus (formato Prometheus)
 *
 * Métricas expostas:
 *   jws.validations.total      - contador total
 *   jws.validations.valid      - contador de válidos
 *   jws.validations.invalid    - contador de inválidos
 *   jws.validations.error      - contador de erros
 *   jws.validation.time        - timer de latência
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwsMetricsService {

    private final MeterRegistry registry;

    private Counter totalCounter;
    private Counter validCounter;
    private Counter invalidCounter;
    private Counter errorCounter;
    private Timer validationTimer;
    private AtomicLong lastValidationTimeMs = new AtomicLong(0);

    @PostConstruct
    public void initMetrics() {
        // Contadores
        totalCounter = Counter.builder("jws.validations.total")
                .description("Total de validações JWS processadas")
                .register(registry);

        validCounter = Counter.builder("jws.validations.valid")
                .description("Total de assinaturas JWS válidas")
                .tag("status", "VALID")
                .register(registry);

        invalidCounter = Counter.builder("jws.validations.invalid")
                .description("Total de assinaturas JWS inválidas")
                .tag("status", "INVALID")
                .register(registry);

        errorCounter = Counter.builder("jws.validations.error")
                .description("Total de erros ao processar JWS")
                .tag("status", "ERROR")
                .register(registry);

        // Timer de latência (registra min, max, média, percentis)
        validationTimer = Timer.builder("jws.validation.time")
                .description("Tempo de processamento de validação JWS")
                .publishPercentiles(0.50, 0.95, 0.99)
                .register(registry);

        // Gauge para o último tempo de validação
        Gauge.builder("jws.validation.last.time.ms", lastValidationTimeMs, AtomicLong::get)
                .description("Tempo da última validação em milissegundos")
                .register(registry);

        log.info("Métricas JWS registradas no Micrometer com sucesso");
    }

    /**
     * Registra o resultado de uma validação nas métricas.
     * Chamado pelo JwsValidationService após cada validação.
     */
    public void recordValidation(ValidationStatus status, String algorithm, long processingTimeMs) {
        // Incrementa contadores
        totalCounter.increment();

        switch (status) {
            case VALID   -> validCounter.increment();
            case INVALID -> invalidCounter.increment();
            case ERROR   -> errorCounter.increment();
        }

        // Registra o tempo no timer
        validationTimer.record(processingTimeMs, TimeUnit.MILLISECONDS);
        lastValidationTimeMs.set(processingTimeMs);

        // Também registra por algoritmo (tag dinâmica)
        Counter.builder("jws.validations.by.algorithm")
                .description("Validações agrupadas por algoritmo")
                .tag("algorithm", algorithm)
                .tag("status", status.name())
                .register(registry)
                .increment();

        log.debug("Métrica registrada: status={}, algoritmo={}, tempo={}ms",
                status, algorithm, processingTimeMs);
    }

    // Getters para o DashboardController
    public double getTotalCount()   { return totalCounter.count(); }
    public double getValidCount()   { return validCounter.count(); }
    public double getInvalidCount() { return invalidCounter.count(); }
    public double getErrorCount()   { return errorCounter.count(); }
    public double getAvgTimeMs()    {
        long count = validationTimer.count();
        return count == 0 ? 0 : validationTimer.totalTime(TimeUnit.MILLISECONDS) / count;
    }
}
