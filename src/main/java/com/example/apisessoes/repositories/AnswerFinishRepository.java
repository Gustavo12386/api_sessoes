package com.example.apisessoes.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.apisessoes.entities.AnswerFinishSessions;


public interface AnswerFinishRepository extends JpaRepository<AnswerFinishSessions, UUID> {
    
}
