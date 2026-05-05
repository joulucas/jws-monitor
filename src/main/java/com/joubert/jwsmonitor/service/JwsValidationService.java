package com.joubert.jwsmonitor.service;

import com.joubert.jwsmonitor.metrics.JwsMetricsService;
import com.joubert.jwsmonitor.model.ValidationEvent;
import com.joubert.jwsmonitor.model.ValidationEvent.ValidationStatus;
import com.joubert.jwsmonitor.model.ValidationEventRepository;
import com.joubert.jwsmonitor.model.ValidationRequest;
import com.joubert.jwsmonitor.model.ValidationResponse;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.ECDSAVerifier;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.ECKey;
import com.nimbusds.jose.jwk.RSAKey;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.interfaces.ECPublicKey;
import java.security.interfaces.RSAPublicKey;
import java.time.LocalDateTime;

/**
 * Serviço responsável por:
 * 1. Parsear o token JWS
 * 2. Validar a assinatura com a chave pública
 * 3. Persistir o evento
 * 4. Registrar métricas no Micrometer
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwsValidationService {

    private final ValidationEventRepository repository;
    private final JwsMetricsService metricsService;
    private final KeyManagementService keyManagementService;

    /**
     * Valida um token JWS e retorna o resultado detalhado.
     *
     * @param request Contém o token JWS e, opcionalmente, uma chave pública PEM
     * @param sourceIp IP de origem da requisição (para auditoria)
     * @return ValidationResponse com resultado, payload decodificado e métricas
     */
    public ValidationResponse validate(ValidationRequest request, String sourceIp) {
        long startTime = System.currentTimeMillis();
        ValidationStatus status;
        String failureReason = null;
        String algorithm = "UNKNOWN";
        String payload = null;

        try {
            // 1. Parsear o token JWS
            JWSObject jwsObject = JWSObject.parse(request.getJwsToken());
            algorithm = jwsObject.getHeader().getAlgorithm().getName();

            log.debug("Validando token JWS com algoritmo: {}", algorithm);

            // 2. Obter o verificador correto para o algoritmo
            JWSVerifier verifier = buildVerifier(algorithm, request.getPublicKeyPem());

            // 3. Verificar a assinatura
            boolean isValid = jwsObject.verify(verifier);

            if (isValid) {
                status = ValidationStatus.VALID;
                payload = jwsObject.getPayload().toString();
                log.debug("Assinatura JWS válida. Algoritmo: {}", algorithm);
            } else {
                status = ValidationStatus.INVALID;
                failureReason = "Assinatura inválida: não corresponde ao payload";
                log.warn("Assinatura JWS inválida para token com algoritmo {}", algorithm);
            }

        } catch (Exception e) {
            status = ValidationStatus.ERROR;
            failureReason = "Erro ao processar JWS: " + e.getMessage();
            log.error("Erro ao validar token JWS: {}", e.getMessage(), e);
        }

        long processingTime = System.currentTimeMillis() - startTime;

        // 4. Persistir o evento no banco
        ValidationEvent event = ValidationEvent.builder()
                .tokenPreview(truncate(request.getJwsToken(), 80))
                .algorithm(algorithm)
                .status(status)
                .failureReason(failureReason)
                .processingTimeMs(processingTime)
                .validatedAt(LocalDateTime.now())
                .sourceIp(sourceIp)
                .build();

        repository.save(event);

        // 5. Atualizar métricas do Micrometer
        metricsService.recordValidation(status, algorithm, processingTime);

        return ValidationResponse.builder()
                .valid(status == ValidationStatus.VALID)
                .algorithm(algorithm)
                .status(status.name())
                .failureReason(failureReason)
                .processingTimeMs(processingTime)
                .validatedAt(LocalDateTime.now())
                .payload(payload)
                .build();
    }

    /**
     * Constrói o verificador JWS de acordo com o algoritmo.
     * RS256/RS384/RS512 usam RSA; ES256/ES384/ES512 usam ECDSA.
     */
    private JWSVerifier buildVerifier(String algorithm, String customPem) throws Exception {
        if (algorithm.startsWith("RS")) {
            RSAPublicKey publicKey = customPem != null
                    ? (RSAPublicKey) keyManagementService.loadRsaPublicKey(customPem)
                    : keyManagementService.getDefaultRsaPublicKey();
            return new RSASSAVerifier(publicKey);
        } else if (algorithm.startsWith("ES")) {
            ECPublicKey ecPublicKey = customPem != null
                    ? (ECPublicKey) keyManagementService.loadEcPublicKey(customPem)
                    : keyManagementService.getDefaultEcPublicKey();
            return new ECDSAVerifier(ecPublicKey);
        } else {
            throw new IllegalArgumentException("Algoritmo não suportado: " + algorithm +
                    ". Suportados: RS256, RS384, RS512, ES256, ES384, ES512");
        }
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return "";
        return s.length() <= maxLen ? s : s.substring(0, maxLen) + "...";
    }
}
