package com.example.apisessoes.services;
import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.apisessoes.entities.Especiality;
import com.example.apisessoes.entities.GoogleToken;
import com.example.apisessoes.repositories.EspecialityRepository;
import com.example.apisessoes.repositories.GoogleTokenRepository;
import com.google.api.client.googleapis.auth.oauth2.GoogleRefreshTokenRequest;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GoogleTokenService {
    private final GoogleTokenRepository googleTokenRepository;
		private final EspecialityRepository especialityRepository;
	    private final HttpTransport transport;
	    private final JsonFactory jsonFactory;

	     @Value("${google.oauth.client-id}")
	    private String clientId;

	    @Value("${google.oauth.client-secret}")
	    private String clientSecret;
	    
	    @Transactional
	    public GoogleToken saveAuthorization(
	            UUID especializationId,
	            String googleEmail,
	            String accessToken,
	            String refreshToken,
	            Long expiresInSeconds) {

	        Especiality especiality = especialityRepository
	                .findById(especializationId)
	                .orElseThrow(() -> new RuntimeException(
	                        "Profissional não encontrado."
	                ));

	        GoogleToken token = googleTokenRepository
	                .findByEspeciality_EspecializationId(especializationId)
	                .orElseGet(GoogleToken::new);

	        token.setEspeciality(especiality);
	        token.setGoogleEmail(googleEmail);
	        token.setAccessToken(accessToken);

	        // Não sobrescreve o refresh token existente com null.
	        if (refreshToken != null && !refreshToken.isBlank()) {
	            token.setRefreshToken(refreshToken);
	        }

	        if (token.getRefreshToken() == null) {
	            throw new IllegalStateException(
	                    "Google não forneceu refresh token. "
	                    + "Revogue a autorização anterior e autorize novamente."
	            );
	        }

	        token.setExpiresAt(
	                Instant.now().plusSeconds(expiresInSeconds)
	        );

	        especiality.setGoogleEmail(googleEmail);
	        especialityRepository.save(especiality);

	        return googleTokenRepository.save(token);
	    }


	    public GoogleToken findByEspecializationId(UUID especializationId) {

	        return googleTokenRepository
	                .findByEspeciality_EspecializationId(especializationId)
	                .orElseThrow(() -> new RuntimeException(
	                        "Autorização Google não encontrada para o profissional."
	                ));
	    }

	    @Transactional
	    public String getValidAccessToken(UUID especializationId) {

	        GoogleToken token = findByEspecializationId(especializationId);

	        if (token.getAccessToken() != null
					&& !token.getAccessToken().isBlank()
					&& token.getExpiresAt() != null
					&& token.getExpiresAt().isAfter(Instant.now().plusSeconds(60))) {

				return token.getAccessToken();
			}

	        try {

	            var response = new GoogleRefreshTokenRequest(
	                    transport,
	                    jsonFactory,
	                    token.getRefreshToken(),
	                    clientId,
	                    clientSecret
	            ).execute();

	            token.setAccessToken(response.getAccessToken());

	            token.setExpiresAt(
	                    Instant.now().plusSeconds(response.getExpiresInSeconds())
	            );

	            googleTokenRepository.save(token);

	            return token.getAccessToken();

	        } catch (Exception e) {

	            throw new RuntimeException(
	                    "Não foi possível renovar a autorização Google.",
	                    e
	            );
	        }
	    }

	    @Transactional
	    public void deleteToken(UUID especializationId) {

	        GoogleToken token = findByEspecializationId(especializationId);

	        googleTokenRepository.delete(token);
	    }
}
