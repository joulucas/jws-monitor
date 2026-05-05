package com.joubert.jwsmonitor.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO recebido pelo endpoint de validação.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationRequest {

    /** Token JWS serializado (formato: header.payload.signature) */
    private String jwsToken;

    /** Chave pública em formato PEM (opcional - usa a default se omitido) */
    private String publicKeyPem;
}
