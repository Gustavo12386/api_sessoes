package com.example.apisessoes.services;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


import com.example.apisessoes.dto.auth.GoogleTokenResponse;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.example.apisessoes.entities.GoogleOAuthState;
import com.example.apisessoes.repositories.EspecialityRepository;
import com.example.apisessoes.repositories.GoogleOAuthStateRepository;

import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
@Service
@RequiredArgsConstructor
public class GoogleOAuthService {
    private final GoogleAuthorizationCodeFlow flow;
    private final GoogleOAuthStateRepository stateRepository;
    private final EspecialityRepository especialityRepository;
    private final GoogleTokenService googleTokenService;

    private final HttpTransport transport;
    private final JsonFactory jsonFactory;
    
    @Value("${google.oauth.client-id}")
    private String clientId;

    @Value("${google.oauth.redirect-uri}")
    private String redirectUri;

    @Value("${google.oauth.allowed-domain}")
    private String allowedDomain;
    
    public String generateAuthorizationUrl(UUID especializationId) {

        especialityRepository.findById(especializationId)
                .orElseThrow(() -> new RuntimeException(
                        "Profissional não encontrado."
                ));

        String state = UUID.randomUUID().toString();

        GoogleOAuthState oauthState = new GoogleOAuthState(
                state,
                especializationId,
                Instant.now().plusSeconds(600)
        );

        stateRepository.save(oauthState);

        return flow.newAuthorizationUrl()
                .setRedirectUri(redirectUri)
                .setState(state)
                .set("prompt", "consent")
                .build();
    }

    @Transactional
    public GoogleTokenResponse processCallback(String code, String state) {

        GoogleOAuthState oauthState = stateRepository.findById(state)
                .orElseThrow(() -> new RuntimeException(
                        "Estado OAuth inválido ou já utilizado."
                ));

        if (oauthState.getExpiresAt().isBefore(Instant.now())) {

            stateRepository.delete(oauthState);

            throw new RuntimeException(
                    "A autorização expirou. Inicie novamente."
            );
        }

        UUID especializationId = oauthState.getEspecializationId();

        stateRepository.delete(oauthState);

        try {

            // Resposta original da biblioteca Google
            com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse tokenResponse =
                    flow.newTokenRequest(code)
                            .setRedirectUri(redirectUri)
                            .execute();

            GoogleIdTokenVerifier verifier =
                    new GoogleIdTokenVerifier.Builder(
                            transport,
                            jsonFactory
                    )
                    .setAudience(List.of(clientId))
                    .build();

            GoogleIdToken idToken =
                    verifier.verify(tokenResponse.getIdToken());

            if (idToken == null) {
                throw new RuntimeException(
                        "Não foi possível validar a identidade Google."
                );
            }

            GoogleIdToken.Payload payload = idToken.getPayload();

            String googleEmail = payload.getEmail();

            if (googleEmail == null || googleEmail.isBlank()
                    || !Boolean.TRUE.equals(payload.getEmailVerified())) {

                throw new RuntimeException(
                        "O e-mail Google não foi validado."
                );
            }

            String domain = googleEmail.substring(
                    googleEmail.lastIndexOf("@") + 1
            );

            if (!domain.equalsIgnoreCase(allowedDomain)) {
                throw new RuntimeException(
                        "Utilize a conta Google Workspace da clínica."
                );
            }

            googleTokenService.saveAuthorization(
                    especializationId,
                    googleEmail,
                    tokenResponse.getAccessToken(),
                    tokenResponse.getRefreshToken(),
                    tokenResponse.getExpiresInSeconds()
            );

            // DTO da sua aplicação
            return new GoogleTokenResponse(
                    null,
                    especializationId,
                    googleEmail,
                    Instant.now().plusSeconds(
                            tokenResponse.getExpiresInSeconds()
                    ),
                    true
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Erro ao concluir a autorização Google.",
                    e
            );
        }
    }
}
