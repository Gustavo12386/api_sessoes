package com.example.apisessoes.services;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.security.MessageDigest;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Service;

import com.example.apisessoes.config.WhatsAppWebhookConfig;

@Service
public class WhatsAppWebhookVerificationService {
     private final WhatsAppWebhookConfig config;

    public WhatsAppWebhookVerificationService(
            WhatsAppWebhookConfig config
    ) {
        this.config = config;
    }

    public boolean validarVerifyToken(String tokenRecebido) {

        String verifyToken = config.getVerifyToken();

        if (tokenRecebido == null ||
                verifyToken == null ||
                verifyToken.isBlank()) {
            return false;
        }

        return MessageDigest.isEqual(
                verifyToken.getBytes(StandardCharsets.UTF_8),
                tokenRecebido.getBytes(StandardCharsets.UTF_8)
        );
    }

    public boolean validarAssinatura(
            byte[] body,
            String assinaturaRecebida
    ) {

        try {

            String appSecret = config.getAppSecret();

            if (body == null ||
                    assinaturaRecebida == null ||
                    appSecret == null ||
                    appSecret.isBlank()) {
                return false;
            }

            if (!assinaturaRecebida.startsWith("sha256=")) {
                return false;
            }

            String assinaturaHex =
                    assinaturaRecebida.substring(7);

            byte[] assinaturaInformada =
                    HexFormat.of().parseHex(assinaturaHex);

            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey = new SecretKeySpec(
                    appSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(secretKey);

            byte[] assinaturaCalculada = mac.doFinal(body);

            return MessageDigest.isEqual(
                    assinaturaCalculada,
                    assinaturaInformada
            );

        } catch (Exception exception) {

            return false;
        }
    }
}
