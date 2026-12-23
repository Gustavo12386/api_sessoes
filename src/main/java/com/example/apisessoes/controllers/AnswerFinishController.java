package com.example.apisessoes.controllers;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.apisessoes.dto.patient.AnswerFinishDTO;
import com.example.apisessoes.entities.AnswerFinishSessions;

import com.example.apisessoes.services.AnswerFinishService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/answer")
@RequiredArgsConstructor
public class AnswerFinishController {

    private final AnswerFinishService service;

    @PostMapping("/save")
    public ResponseEntity<Map<String, Object>> save(@RequestBody AnswerFinishDTO answer) {

        AnswerFinishSessions answer_sessions = service.saveAnswerFinish(answer);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(Map.of(
                "message", "Resposta salva com sucesso!",
                "finishId", answer_sessions.getFinishId()
            ));
    }
}
