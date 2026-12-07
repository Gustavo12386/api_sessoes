package com.example.apisessoes.entities;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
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
@Table(name = "tb_google_token")
public class GoogleToken {
     @Id
	 @GeneratedValue(strategy = GenerationType.UUID)
	 private UUID id;

	 @OneToOne(fetch = FetchType.LAZY)
	 @JoinColumn(
	        name = "especialization_id",
	        referencedColumnName = "especialization_id",
	        nullable = false,
	        unique = true
    )
	    private Especiality especiality;

	    @Column(nullable = false)
	    private String accessToken;

	    @Column(nullable = false)
	    private String refreshToken;

	    @Column(nullable = false)
	    private String googleEmail;

	    private Instant expiresAt;
}
