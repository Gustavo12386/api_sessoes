package com.example.apisessoes.services;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.example.apisessoes.dto.patient.PaymentApprovedEvent;
import com.example.apisessoes.entities.Appointment;
import com.example.apisessoes.entities.Information;
import com.example.apisessoes.repositories.AppointmentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentApprovedList {
    
    private final GoogleCalendarService googleCalendarService;
     private final WhatsAppNotificationService whatsappNotificationService;
    private final AppointmentRepository appointmentRepository;
    private final EmailNotificationService emailNotificationService;

   @TransactionalEventListener(
    phase = TransactionPhase.AFTER_COMMIT
)
public void handlePaymentApproved(PaymentApprovedEvent event) {

    log.info(
        "Pagamento aprovado: {}. Agendamentos: {}",
        event.paymentId(),
        event.appointmentIds().size()
    );

    for (UUID appointmentId : event.appointmentIds()) {

        try {
            String meetLink =
                googleCalendarService.createMeetForAppointment(
                    appointmentId
                );

            if (meetLink == null || meetLink.isBlank()) {
                log.warn(
                    "Meet não criado para Appointment ID: {}",
                    appointmentId
                );
                continue;
            }

            Appointment appointment =
                appointmentRepository.findAppointmentWithDetails(
                    appointmentId
                ).orElseThrow(() ->
                    new IllegalArgumentException(
                        "Agendamento não encontrado: " + appointmentId
                    )
                );

            Information information = appointment.getPatient();

            emailNotificationService.notificarProfissional(
                information,
                appointment,
                meetLink
            );

               try {

                whatsappNotificationService.notificarPaciente(
                        information,
                        appointment,
                        meetLink
                );

                log.info(
                        "Notificação WhatsApp processada para Information ID: {}",
                        event.informationId()
                );

            } catch (Exception e) {

                log.error(
                        "Falha ao enviar WhatsApp ao paciente. Information ID: {}",
                        event.informationId(),
                        e
                );
            }

        } catch (Exception e) {
            log.error(
                "Erro ao processar Appointment ID: {}",
                appointmentId,
                e
            );
        }
    }
}
}
