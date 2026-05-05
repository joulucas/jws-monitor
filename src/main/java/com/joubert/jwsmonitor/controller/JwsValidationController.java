package com.joubert.jwsmonitor.controller;

import com.joubert.jwsmonitor.model.ValidationRequest;
import com.joubert.jwsmonitor.model.ValidationResponse;
import com.joubert.jwsmonitor.service.JwsGeneratorService;
import com.joubert.jwsmonitor.service.JwsValidationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * API REST do sistema de monitoramento JWS.
 *
 * Endpoints:
 *   POST /api/validate         - valida um token JWS
 *   POST /api/test/generate    - gera um token JWS de teste (RS256)
 *   POST /api/test/generate/ec - gera um token JWS de teste (ES256)
 *   POST /api/test/generate/invalid - gera um token JWS adulterado
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class JwsValidationController {

    private final JwsValidationService validationService;
    private final JwsGeneratorService generatorService;

    /**
     * Valida um token JWS recebido.
     * Exemplo de body:
     * {
     *   "jwsToken": "eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ1c2VyMSJ9.assinatura..."
     * }
     */
    @PostMapping("/validate")
    public ResponseEntity<ValidationResponse> validate(
            @RequestBody ValidationRequest request,
            HttpServletRequest httpRequest) {

        log.info("Requisição de validação recebida de: {}", httpRequest.getRemoteAddr());

        ValidationResponse response = validationService.validate(
                request,
                httpRequest.getRemoteAddr()
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Gera um token JWS RS256 válido (para testar o sistema).
     * Útil durante demonstrações do TCC.
     */
    @PostMapping("/test/generate")
    public ResponseEntity<Map<String, String>> generateRsaToken(
            @RequestBody(required = false) Map<String, Object> payload) throws Exception {

        if (payload == null) {
            payload = new HashMap<>();
            payload.put("sub", "usuario-teste");
            payload.put("iss", "api-simulada");
            payload.put("iat", System.currentTimeMillis() / 1000);
        }

        String token = generatorService.generateRsaToken(payload);
        return ResponseEntity.ok(Map.of(
                "algorithm", "RS256",
                "token", token,
                "description", "Token JWS válido assinado com RS256"
        ));
    }

    /**
     * Gera um token JWS ES256 válido.
     */
    @PostMapping("/test/generate/ec")
    public ResponseEntity<Map<String, String>> generateEcToken(
            @RequestBody(required = false) Map<String, Object> payload) throws Exception {

        if (payload == null) {
            payload = new HashMap<>();
            payload.put("sub", "usuario-teste-ec");
            payload.put("iss", "api-simulada");
            payload.put("iat", System.currentTimeMillis() / 1000);
        }

        String token = generatorService.generateEcToken(payload);
        return ResponseEntity.ok(Map.of(
                "algorithm", "ES256",
                "token", token,
                "description", "Token JWS válido assinado com ES256"
        ));
    }

    /**
     * Gera um token JWS com assinatura adulterada.
     * Deve resultar em status INVALID ao validar.
     */
    @PostMapping("/test/generate/invalid")
    public ResponseEntity<Map<String, String>> generateInvalidToken() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("sub", "atacante");
        payload.put("iss", "fonte-maliciosa");

        String token = generatorService.generateInvalidToken(payload);
        return ResponseEntity.ok(Map.of(
                "algorithm", "RS256",
                "token", token,
                "description", "Token JWS com assinatura adulterada (deve falhar na validação)"
        ));
    }
}
