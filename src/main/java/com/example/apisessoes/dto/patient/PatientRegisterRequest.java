package com.example.apisessoes.dto.patient;

import java.time.LocalDate;

import java.util.List;
import java.util.UUID;


public record PatientRegisterRequest(
		UUID especialityId,
	    String especiality_name,
	    String name,
	    String phone,
	    String email,
	    String password,
	    LocalDate date_birth,	    
	    List<AppointmentDTO> appointments
	    ) {

}
