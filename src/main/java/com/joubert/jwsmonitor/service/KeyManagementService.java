package com.joubert.jwsmonitor.service;

import com.nimbusds.jose.jwk.gen.ECKeyGenerator;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.ECKey;
import com.nimbusds.jose.jwk.RSAKey;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.interfaces.ECPublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Gerencia as chaves criptográficas do sistema.
 * Na inicialização, gera um par RSA e um par EC para uso em demonstrações.
 * Em produção, essas chaves viriam de um Key Management System (KMS) ou vault.
 */
@Slf4j
@Service
public class KeyManagementService {

    @Getter private RSAKey defaultRsaKeyPair;
    @Getter private ECKey defaultEcKeyPair;

    /**
     * Gera as chaves na inicialização da aplicação.
     * RSA 2048 bits e EC com curva P-256 (padrão para ES256).
     */
    @PostConstruct
    public void generateDefaultKeys() throws Exception {
        log.info("Gerando par de chaves RSA-2048 padrão...");
        defaultRsaKeyPair = new RSAKeyGenerator(2048)
                .keyID("rsa-default-key")
                .generate();

        log.info("Gerando par de chaves EC P-256 padrão...");
        defaultEcKeyPair = new ECKeyGenerator(Curve.P_256)
                .keyID("ec-default-key")
                .generate();

        log.info("Chaves geradas com sucesso. RSA KeyID: {}, EC KeyID: {}",
                defaultRsaKeyPair.getKeyID(), defaultEcKeyPair.getKeyID());
    }

    /** Retorna a chave pública RSA padrão */
    public RSAPublicKey getDefaultRsaPublicKey() throws Exception {
        return defaultRsaKeyPair.toRSAPublicKey();
    }

    /** Retorna a chave pública EC padrão */
    public ECPublicKey getDefaultEcPublicKey() throws Exception {
        return defaultEcKeyPair.toECPublicKey();
    }

    /** Carrega uma chave pública RSA a partir de uma string PEM */
    public PublicKey loadRsaPublicKey(String pem) throws Exception {
        String stripped = pem
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
        byte[] decoded = Base64.getDecoder().decode(stripped);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePublic(new X509EncodedKeySpec(decoded));
    }

    /** Carrega uma chave pública EC a partir de uma string PEM */
    public PublicKey loadEcPublicKey(String pem) throws Exception {
        String stripped = pem
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
        byte[] decoded = Base64.getDecoder().decode(stripped);
        KeyFactory kf = KeyFactory.getInstance("EC");
        return kf.generatePublic(new X509EncodedKeySpec(decoded));
    }
}
