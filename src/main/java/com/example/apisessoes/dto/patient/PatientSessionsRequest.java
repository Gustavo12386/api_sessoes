package com.example.apisessoes.dto.patient;

import java.util.List;
import java.util.UUID;

public record PatientSessionsRequest(
    UUID patientId,
    UUID especialityId,
    List<AppointmentDTO> appointments
) {}
