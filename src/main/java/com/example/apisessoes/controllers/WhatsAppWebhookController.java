package com.example.apisessoes.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.apisessoes.services.WhatsAppWebhookService;
import com.example.apisessoes.services.WhatsAppWebhookVerificationService;

@RestController
@RequestMapping("/webhooks/whatsapp")
public class WhatsAppWebhookController {
     private final WhatsAppWebhookVerificationService verificationService;

    private final WhatsAppWebhookService webhookService;

    public WhatsAppWebhookController(
            WhatsAppWebhookVerificationService verificationService,
            WhatsAppWebhookService webhookService
    ) {

        this.verificationService = verificationService;
        this.webhookService = webhookService;
    }

    @GetMapping(produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> verificarWebhook(

            @RequestParam(name = "hub.mode", required = false)
            String mode,

            @RequestParam(name = "hub.verify_token", required = false)
            String verifyToken,

            @RequestParam(name = "hub.challenge", required = false)
            String challenge

    ) {

        if (!"subscribe".equals(mode)) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Modo de inscrição inválido.");
        }

        if (!verificationService.validarVerifyToken(verifyToken)) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Token de verificação inválido.");
        }

        if (challenge == null || challenge.isBlank()) {

            return ResponseEntity
                    .badRequest()
                    .body("Challenge não informado.");
        }

        return ResponseEntity
                .ok()
                .contentType(MediaType.TEXT_PLAIN)
                .body(challenge);
    }

    @PostMapping
    public ResponseEntity<Void> receberWebhook(

            @RequestBody byte[] payload,

            @RequestHeader(
                    name = "X-Hub-Signature-256",
                    required = false
            )
            String assinatura

    ) {

        boolean assinaturaValida =
                verificationService.validarAssinatura(
                        payload,
                        assinatura
                );

        if (!assinaturaValida) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        try {

            webhookService.processarWebhook(payload);

            return ResponseEntity.ok().build();

        } catch (Exception exception) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }
}
