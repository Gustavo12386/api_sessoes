package com.example.apisessoes.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.apisessoes.entities.GoogleOAuthState;

public interface GoogleOAuthStateRepository extends JpaRepository<GoogleOAuthState, String> {

}