package com.example.apisessoes.entities;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_google_oauth_state")
public class GoogleOAuthState {
	 @Id
	 @Column(name = "state", nullable = false, unique = true)
	 private String state;

	 @Column(name = "especialization_id", nullable = false)
	 private UUID especializationId;

	 @Column(name = "expires_at", nullable = false)
	 private Instant expiresAt;
}
