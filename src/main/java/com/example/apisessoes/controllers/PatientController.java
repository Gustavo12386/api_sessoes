package com.example.apisessoes.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.apisessoes.dto.patient.AppointmentResponse;
import com.example.apisessoes.dto.patient.PatientMeResponse;
import com.example.apisessoes.services.AppointmentService;
import com.example.apisessoes.services.InformationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientController {
	
	@Autowired
	private InformationService informationService;
	
	@Autowired
	private AppointmentService appointmentService;

    @GetMapping("/me")
    public ResponseEntity<PatientMeResponse> getAuthenticatedPatient(
            Authentication authentication) {

        String email = authentication.getName();

        PatientMeResponse patient =
                informationService.getPatientByEmail(email);

        return ResponseEntity.ok(patient);
    }
    
    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentResponse>> getAppointments(
            Authentication authentication) {

        String email = authentication.getName();

        List<AppointmentResponse> appointments =
            appointmentService.getAppointmentsByPatient(email);

        return ResponseEntity.ok(appointments);
    }
    
    @DeleteMapping("/appointments/{id}")
    public ResponseEntity<Void> deleteAppointment(
            @PathVariable UUID id,
            Authentication authentication) {

        String email = authentication.getName();

        appointmentService.deleteAppointment(id, email);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/appointments/{id}/finish")
    public ResponseEntity<Void> finishAppointment(
            @PathVariable UUID id,
            Authentication authentication) {

        String email = authentication.getName();

        appointmentService.finishAppointment(id, email);

        return ResponseEntity.noContent().build();
    }
}
