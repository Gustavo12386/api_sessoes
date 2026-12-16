package com.example.apisessoes.services;

import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.example.apisessoes.entities.Appointment;
import com.example.apisessoes.entities.Information;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class WhatsAppNotificationService {
    private final WhatsAppService whatsappService;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    public void notificarPaciente(Information information, Appointment appointment, String meetLink) {

        if (information == null) {
            throw new IllegalArgumentException(
                    "Cadastro do paciente não informado."
            );
        }

        if (appointment.getDate_scheduled() == null
                || appointment.getHour() == null) {

            throw new IllegalStateException(
                    "Data ou horário da consulta não informado."
            );
        }

        String data = appointment.getDate_scheduled()
                .format(DATE_FORMAT);

        String horario = appointment.getScheduled_hour()
                .format(TIME_FORMAT);

        whatsappService.enviarTemplate(
                information.getPhone(),
                information.getName(),
                data,
                horario,
                meetLink
        );

        log.info(
                "Notificação WhatsApp solicitada para Information ID: {}",
                information.getId()
        );
    }
}
