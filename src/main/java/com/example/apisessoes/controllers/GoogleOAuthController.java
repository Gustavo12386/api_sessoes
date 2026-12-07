package com.example.apisessoes.controllers;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.apisessoes.dto.auth.GoogleTokenResponse;
import com.example.apisessoes.services.GoogleOAuthService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/google")
@RequiredArgsConstructor
public class GoogleOAuthController {

      private final GoogleOAuthService googleOAuthService;

	  @Value("${google.oauth.connect-key}")
	  private String connectKey;
	  
	  @GetMapping("/connect/{especializationId}")
      public ResponseEntity<Void> connect(
            @PathVariable UUID especializationId,
            @RequestHeader(
                value = "X-Integration-Admin-Key",
                required = false
            ) String receivedKey) {

        if (receivedKey == null || !MessageDigest.isEqual(
                connectKey.getBytes(StandardCharsets.UTF_8),
                receivedKey.getBytes(StandardCharsets.UTF_8))) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        String authorizationUrl = googleOAuthService
                .generateAuthorizationUrl(especializationId);

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(authorizationUrl))
                .build();
    }

    @GetMapping("/oauth/callback")
    public ResponseEntity<GoogleTokenResponse> callback(
            @RequestParam String code,
            @RequestParam String state) {

        GoogleTokenResponse response = googleOAuthService
                .processCallback(code, state);

        return ResponseEntity.ok(response);
    }
}
