package com.joubert.jwsmonitor.service;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.ECDSASigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Serviço que simula uma API externa gerando tokens JWS.
 * Usado para demonstrar o fluxo completo no TCC.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwsGeneratorService {

    private final KeyManagementService keyManagementService;

    /**
     * Gera um token JWS válido assinado com RS256 (RSA + SHA-256).
     *
     * @param payload Dados a incluir no token (ex: {"sub":"user1","iss":"api-teste"})
     * @return Token JWS serializado no formato header.payload.signature
     */
    public String generateRsaToken(Map<String, Object> payload) throws Exception {
        JWSObject jwsObject = new JWSObject(
                new JWSHeader.Builder(JWSAlgorithm.RS256)
                        .keyID(keyManagementService.getDefaultRsaKeyPair().getKeyID())
                        .build(),
                new Payload(payload)
        );

        jwsObject.sign(new RSASSASigner(keyManagementService.getDefaultRsaKeyPair()));
        String token = jwsObject.serialize();

        log.debug("Token JWS RS256 gerado: {}...", token.substring(0, Math.min(40, token.length())));
        return token;
    }

    /**
     * Gera um token JWS válido assinado com ES256 (EC + SHA-256).
     */
    public String generateEcToken(Map<String, Object> payload) throws Exception {
        JWSObject jwsObject = new JWSObject(
                new JWSHeader.Builder(JWSAlgorithm.ES256)
                        .keyID(keyManagementService.getDefaultEcKeyPair().getKeyID())
                        .build(),
                new Payload(payload)
        );

        jwsObject.sign(new ECDSASigner(keyManagementService.getDefaultEcKeyPair()));
        String token = jwsObject.serialize();

        log.debug("Token JWS ES256 gerado: {}...", token.substring(0, Math.min(40, token.length())));
        return token;
    }

    /**
     * Gera um token JWS INVÁLIDO (assinatura adulterada) para testar detecção de falhas.
     * Usa o payload legítimo mas altera os últimos bytes da assinatura.
     */
    public String generateInvalidToken(Map<String, Object> payload) throws Exception {
        String validToken = generateRsaToken(payload);
        // Corrompe a assinatura trocando os últimos 4 chars
        int len = validToken.length();
        return validToken.substring(0, len - 4) + "XXXX";
    }
}
