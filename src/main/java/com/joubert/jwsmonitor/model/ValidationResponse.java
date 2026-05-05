package com.joubert.jwsmonitor.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO retornado pelo endpoint de validação.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResponse {

    private boolean valid;
    private String algorithm;
    private String status;
    private String failureReason;
    private long processingTimeMs;
    private LocalDateTime validatedAt;
    private String payload;  // payload decodificado (se válido)
}
