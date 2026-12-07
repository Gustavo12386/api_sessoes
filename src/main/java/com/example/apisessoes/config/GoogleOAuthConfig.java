package com.example.apisessoes.config;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.calendar.CalendarScopes;

@Configuration
public class GoogleOAuthConfig {
    @Value("${google.oauth.client-id}")
    private String clientId;

    @Value("${google.oauth.client-secret}")
    private String clientSecret;

    @Bean
    public HttpTransport googleHttpTransport()
            throws GeneralSecurityException, IOException {
        return GoogleNetHttpTransport.newTrustedTransport();
    }


    @Bean
    public JsonFactory googleJsonFactory() {
        return GsonFactory.getDefaultInstance();
    }

    @Bean
    public GoogleAuthorizationCodeFlow googleAuthorizationCodeFlow(
            HttpTransport transport,
            JsonFactory jsonFactory) {

        List<String> scopes = List.of(
                "openid",
                "email",
                CalendarScopes.CALENDAR_EVENTS_OWNED
        );

         return new GoogleAuthorizationCodeFlow.Builder(
                transport,
                jsonFactory,
                clientId,
                clientSecret,
                scopes
        )
                .setAccessType("offline")
                .build();
    }
}
