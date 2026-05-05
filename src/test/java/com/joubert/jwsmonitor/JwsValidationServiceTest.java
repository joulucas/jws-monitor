package com.joubert.jwsmonitor;

import com.joubert.jwsmonitor.model.ValidationRequest;
import com.joubert.jwsmonitor.model.ValidationResponse;
import com.joubert.jwsmonitor.service.JwsGeneratorService;
import com.joubert.jwsmonitor.service.JwsValidationService;
import com.joubert.jwsmonitor.service.KeyManagementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de integração do fluxo completo de validação JWS.
 * Cobre os cenários do Capítulo 5 do TCC.
 */
@SpringBootTest
class JwsValidationServiceTest {

    @Autowired
    private JwsValidationService validationService;

    @Autowired
    private JwsGeneratorService generatorService;

    @Autowired
    private KeyManagementService keyManagementService;

    private Map<String, Object> testPayload;

    @BeforeEach
    void setUp() {
        testPayload = Map.of(
                "sub", "user-teste",
                "iss", "api-simulada",
                "iat", System.currentTimeMillis() / 1000
        );
    }

    // ======== Cenário 1: Token RSA válido ========

    @Test
    @DisplayName("Deve validar com sucesso um token JWS assinado com RS256")
    void deveValidarTokenRs256Valido() throws Exception {
        // Arrange
        String token = generatorService.generateRsaToken(testPayload);
        ValidationRequest request = ValidationRequest.builder()
                .jwsToken(token)
                .build();

        // Act
        ValidationResponse response = validationService.validate(request, "127.0.0.1");

        // Assert
        assertThat(response.isValid()).isTrue();
        assertThat(response.getStatus()).isEqualTo("VALID");
        assertThat(response.getAlgorithm()).isEqualTo("RS256");
        assertThat(response.getProcessingTimeMs()).isGreaterThanOrEqualTo(0);
        assertThat(response.getPayload()).contains("user-teste");
    }

    // ======== Cenário 2: Token EC válido ========

    @Test
    @DisplayName("Deve validar com sucesso um token JWS assinado com ES256")
    void deveValidarTokenEs256Valido() throws Exception {
        String token = generatorService.generateEcToken(testPayload);
        ValidationRequest request = ValidationRequest.builder()
                .jwsToken(token)
                .build();

        ValidationResponse response = validationService.validate(request, "127.0.0.1");

        assertThat(response.isValid()).isTrue();
        assertThat(response.getAlgorithm()).isEqualTo("ES256");
    }

    // ======== Cenário 3: Assinatura adulterada ========

    @Test
    @DisplayName("Deve detectar assinatura JWS adulterada como INVÁLIDA")
    void deveDetectarAssinaturaAdulterada() throws Exception {
        String invalidToken = generatorService.generateInvalidToken(testPayload);
        ValidationRequest request = ValidationRequest.builder()
                .jwsToken(invalidToken)
                .build();

        ValidationResponse response = validationService.validate(request, "127.0.0.1");

        assertThat(response.isValid()).isFalse();
        assertThat(response.getStatus()).isIn("INVALID", "ERROR");
    }

    // ======== Cenário 4: Token malformado ========

    @Test
    @DisplayName("Deve retornar ERROR para token JWS com formato inválido")
    void deveRetornarErrorParaTokenMalformado() {
        ValidationRequest request = ValidationRequest.builder()
                .jwsToken("nao.e.um.token.jws.valido")
                .build();

        ValidationResponse response = validationService.validate(request, "127.0.0.1");

        assertThat(response.isValid()).isFalse();
        assertThat(response.getStatus()).isEqualTo("ERROR");
        assertThat(response.getFailureReason()).isNotBlank();
    }

    // ======== Cenário 5: Token vazio ========

    @Test
    @DisplayName("Deve retornar ERROR para token JWS vazio ou nulo")
    void deveRetornarErrorParaTokenVazio() {
        ValidationRequest request = ValidationRequest.builder()
                .jwsToken("")
                .build();

        ValidationResponse response = validationService.validate(request, "127.0.0.1");

        assertThat(response.isValid()).isFalse();
        assertThat(response.getStatus()).isEqualTo("ERROR");
    }
}
