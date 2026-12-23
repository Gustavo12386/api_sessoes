package com.example.apisessoes.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.apisessoes.dto.patient.PatientMeResponse;

import com.example.apisessoes.dto.patient.PatientRegisterRequest;
import com.example.apisessoes.dto.patient.PatientSessionsRequest;
import com.example.apisessoes.entities.Especiality;

import com.example.apisessoes.entities.Information;

import com.example.apisessoes.repositories.EspecialityRepository;

import com.example.apisessoes.repositories.InformationRepository;


import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InformationService {
	
	@Autowired	
	private InformationRepository repository_information;	
	
	@Autowired	
	private EspecialityRepository repository_especialization;	
	
	@Autowired	
	private PasswordEncoder passwordEncoder;
		
	@Autowired
	private final AppointmentService appointmentService;
	

	@Transactional
	public Information register(PatientRegisterRequest request) {

		// 1. Validar agendamentos
		if (request.appointments() == null ||
			request.appointments().isEmpty()) {

			throw new RuntimeException(
				"Selecione pelo menos um horário para a consulta!"
			);
		}

		// 2. Buscar especialidade
		Especiality especiality =
			repository_especialization.findById(request.especialityId())
				.orElseThrow(() ->
					new RuntimeException(
						"Especialidade não encontrada!"
					)
				);

		// 3. Criar paciente
		Information patient = new Information();

		patient.setEspeciality(especiality);
		patient.setEspeciality_name(
			especiality.getEspecializationName()
		);

		patient.setName(request.name());
		patient.setPhone(request.phone());
		patient.setEmail(request.email());

		patient.setPassword(
			passwordEncoder.encode(request.password())
		);

		patient.setDate_birth(request.date_birth());

		// 4. Salvar paciente
		Information savedPatient =
			repository_information.save(patient);

		// 5. Salvar todas as datas e horários selecionados
		appointmentService.saveAppointments(
			savedPatient,
			especiality,
			request.appointments()
		);

		return savedPatient;
	}

	@Transactional
    public Information registerSessions(PatientSessionsRequest request) {

    // 1. Validar agendamentos
    if (request.appointments() == null ||
        request.appointments().isEmpty()) {

        throw new RuntimeException(
            "Selecione pelo menos um horário!"
        );
    }

    // 2. Buscar paciente existente
    Information patient = repository_information
        .findById(request.patientId())
        .orElseThrow(() ->
            new RuntimeException("Paciente não encontrado!")
        );

    // 3. Recuperar especialidade vinculada ao paciente
    Especiality especiality = patient.getEspeciality();

    if (especiality == null ||
        !especiality.getEspecializationId()
            .equals(request.especialityId())) {

        throw new RuntimeException(
            "A especialidade informada não corresponde ao paciente!"
        );
    }

    // 4. Salvar novos agendamentos vinculados ao paciente existente
    appointmentService.saveAppointments(
        patient,
        especiality,
        request.appointments()
    );

     return patient;
    }
		
	
	public List<Information> getAllInformations() {
        return repository_information.findAll();
    }


	 public PatientMeResponse getPatientByEmail(String email) {

		 Information patient = repository_information.findByEmail(email)
			        .orElseThrow(() -> new ResponseStatusException(
			            HttpStatus.NOT_FOUND,
			            "Paciente não encontrado!"
			        ));

	        return new PatientMeResponse(
				patient.getId(),
				patient.getName(),
				patient.getEmail(),
				patient.getPhone(),
				patient.getDate_birth(),
				patient.getEspeciality() != null
					? patient.getEspeciality().getEspecializationId()
					: null,
				patient.getEspeciality_name()
			);
	    }
	 
	 public String getPatientName(UUID informationId) {

		    Information information = repository_information
		        .findById(informationId)
		        .orElseThrow(() ->
		            new RuntimeException("Paciente não encontrado.")
		        );

		    return information.getName();
		}

}
