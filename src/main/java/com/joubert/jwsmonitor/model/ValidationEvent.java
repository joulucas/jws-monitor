package com.joubert.jwsmonitor.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Representa um evento de validação de assinatura JWS.
 * Cada chamada ao serviço de validação gera um registro aqui.
 */
@Entity
@Table(name = "validation_events")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Token JWS recebido (armazena apenas os primeiros 80 chars por segurança) */
    @Column(length = 100)
    private String tokenPreview;

    /** Algoritmo usado na assinatura (RS256, ES256, etc.) */
    @Column(length = 20)
    private String algorithm;

    /** Resultado da validação */
    @Enumerated(EnumType.STRING)
    private ValidationStatus status;

    /** Motivo da falha (null se válido) */
    @Column(length = 255)
    private String failureReason;

    /** Tempo de processamento em milissegundos */
    private long processingTimeMs;

    /** Momento da validação */
    private LocalDateTime validatedAt;

    /** IP de origem da requisição */
    @Column(length = 50)
    private String sourceIp;

    public enum ValidationStatus {
        VALID, INVALID, ERROR
    }
}
