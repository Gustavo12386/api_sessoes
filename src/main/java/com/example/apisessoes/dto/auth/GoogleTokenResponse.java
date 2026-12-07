package com.example.apisessoes.dto.auth;

import java.time.Instant;
import java.util.UUID;

public record GoogleTokenResponse(UUID id,
	    UUID especializationId,
	    String googleEmail,
	    Instant expiresAt,
	    boolean authorized) {

}
