package com.joubert.jwsmonitor.model;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ValidationEventRepository extends JpaRepository<ValidationEvent, Long> {

    long countByStatus(ValidationEvent.ValidationStatus status);

    @Query("SELECT AVG(v.processingTimeMs) FROM ValidationEvent v")
    Double findAverageProcessingTime();

    /** Últimos 20 eventos para exibir no dashboard */
    List<ValidationEvent> findTop20ByOrderByValidatedAtDesc();

    /** Contagem por algoritmo (para gráfico de pizza) */
    @Query("SELECT v.algorithm, COUNT(v) FROM ValidationEvent v GROUP BY v.algorithm")
    List<Object[]> countByAlgorithm();
}
