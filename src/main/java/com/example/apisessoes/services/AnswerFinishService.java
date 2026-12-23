package com.example.apisessoes.services;

import org.springframework.stereotype.Service;

import com.example.apisessoes.dto.patient.AnswerFinishDTO;
import com.example.apisessoes.entities.AnswerFinishSessions;
import com.example.apisessoes.entities.Information;
import com.example.apisessoes.repositories.AnswerFinishRepository;
import com.example.apisessoes.repositories.InformationRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AnswerFinishService {
    
    private final AnswerFinishRepository answerFinishRepository;
    private final InformationRepository informationRepository;

     public AnswerFinishSessions saveAnswerFinish(AnswerFinishDTO answerFinishDTO) {

        Information patient = informationRepository
            .findById(answerFinishDTO.patientId())
            .orElseThrow(() ->
                new EntityNotFoundException(
                    "Paciente não encontrado."
                )
            );

        AnswerFinishSessions answerFinish =
            new AnswerFinishSessions();

        answerFinish.setAnswer(answerFinishDTO.answer());
        answerFinish.setPatient(patient);

        return answerFinishRepository.save(answerFinish);
    }
}
