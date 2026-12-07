package com.example.apisessoes.dto.patient;

import java.util.List;
import java.util.UUID;

public record PaymentApprovedEvent(
    UUID paymentId,
    UUID informationId,
    List<UUID> appointmentIds) {
    
}
