package com.example.apisessoes.repositories;

import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.apisessoes.entities.GoogleToken;

@Repository
public interface GoogleTokenRepository extends JpaRepository<GoogleToken, UUID> {
	 Optional<GoogleToken> findByEspeciality_EspecializationId(UUID especializationId);

	 Optional<GoogleToken> findByGoogleEmail(String googleEmail);

	 boolean existsByEspeciality_EspecializationId(UUID especializationId);
}
