package com.example.apisessoes.dto.patient;

import java.util.UUID;

public record AnswerFinishDTO(
    UUID patientId,
    String answer 
) {
    
}
