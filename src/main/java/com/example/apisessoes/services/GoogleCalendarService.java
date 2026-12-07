package com.example.apisessoes.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.example.apisessoes.entities.Appointment;

import com.example.apisessoes.repositories.AppointmentRepository;

import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.ConferenceData;
import com.google.api.services.calendar.model.ConferenceSolutionKey;
import com.google.api.services.calendar.model.CreateConferenceRequest;
import com.google.api.services.calendar.model.EntryPoint;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventAttendee;
import com.google.api.services.calendar.model.EventDateTime;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleCalendarService {
    private final AppointmentRepository appointmentRepository;
    private final GoogleTokenService googleTokenService;
    private final HttpTransport transport;
    private final JsonFactory jsonFactory;

    @Value("${google.calendar.application-name}")
    private String applicationName;

    @Value("${google.calendar.time-zone}")
    private String timeZone;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public String createMeetForAppointment(UUID appointmentId) {

        log.info(
            "INICIANDO GOOGLE MEET. Appointment ID: {}",
            appointmentId
        );

        Appointment appointment = appointmentRepository
            .findByIdForUpdate(appointmentId)
            .orElseThrow(() ->
                new IllegalArgumentException("Agendamento não encontrado.")
            );

        // Evita criar outro evento para o mesmo agendamento.
        if (appointment.getGoogleCalendarEventId() != null
                && appointment.getGoogleMeetLink() != null
                && "CREATED".equals(appointment.getGoogleCalendarStatus())) {

            return appointment.getGoogleMeetLink();
        }

        if (appointment.getDate() == null
                || appointment.getHour() == null
                || appointment.getEspeciality() == null) {

            throw new IllegalStateException(
                "Data, horário ou profissional não informados."
            );
        }
        log.info(
                "Appointment recuperado. Especialidade: {}, Data: {}, Horário: {}",
                appointment.getEspeciality().getEspecializationId(),
                appointment.getDate().getCurrentDate(),
                appointment.getHour().getCurrentHour()
            );

        try {

            UUID especializationId = appointment.getEspeciality()
                .getEspecializationId();

            String accessToken =
                googleTokenService.getValidAccessToken(especializationId);

            HttpRequestInitializer requestInitializer = request ->
                request.getHeaders().setAuthorization(
                    "Bearer " + accessToken
                );

            log.info("Token Google obtido para a especialidade: {}", especializationId);

            Calendar calendar = new Calendar.Builder(
                transport,
                jsonFactory,
                requestInitializer
            )
            .setApplicationName(applicationName)
            .build();

            String eventId = appointment.getAppointmentId()
                .toString()
                .replace("-", "")
                .toLowerCase();

            Event event;

            if (appointment.getGoogleCalendarEventId() != null) {

                event = calendar.events()
                    .get(
                        "primary",
                        appointment.getGoogleCalendarEventId()
                    )
                    .execute();

            } else {

                event = createOrGetEvent(
                    calendar,
                    appointment,
                    eventId
                );
            }

            String meetLink = extractMeetLink(event);

            appointment.setGoogleCalendarEventId(event.getId());
            appointment.setGoogleMeetLink(meetLink);

            appointment.setGoogleCalendarStatus(
                meetLink != null ? "CREATED" : "PENDING"
            );


            appointmentRepository.save(appointment);

            return meetLink;           

        } catch (Exception e) {

            appointment.setGoogleCalendarStatus("ERROR");
            appointmentRepository.save(appointment);

            log.error(
                "Erro ao criar evento Google para Appointment ID: {}",
                appointmentId,
                e
            );

            return null;
        }
    }

    private Event createOrGetEvent(Calendar calendar, Appointment appointment, String eventId) throws Exception {

        ZoneId zone = ZoneId.of(timeZone);

        // Data e horário obtidos exclusivamente dos relacionamentos.
        LocalDate data = appointment.getDate().getCurrentDate();

        LocalTime horario = appointment.getHour().getCurrentHour();

        if (data == null || horario == null) {
            throw new IllegalStateException(
                "Data ou horário do atendimento não informados."
            );
        }

        LocalDateTime start = LocalDateTime.of(data, horario);
        LocalDateTime end = start.plusMinutes(90);

        OffsetDateTime startOffset =
            start.atZone(zone).toOffsetDateTime();

        OffsetDateTime endOffset =
            end.atZone(zone).toOffsetDateTime();

        EventDateTime startDateTime = new EventDateTime()
            .setDateTime(convertToGoogleDateTime(startOffset))
            .setTimeZone(zone.getId());

        EventDateTime endDateTime = new EventDateTime()
            .setDateTime(convertToGoogleDateTime(endOffset))
            .setTimeZone(zone.getId());

        List<EventAttendee> attendees = new ArrayList<>();

        String emailPaciente = appointment.getPatient().getEmail();

        if (emailPaciente != null && !emailPaciente.isBlank()) {
            attendees.add(
                new EventAttendee().setEmail(emailPaciente)
            );
        }

        ConferenceData conferenceData = new ConferenceData()
            .setCreateRequest(
                new CreateConferenceRequest()
                    .setRequestId(eventId)
                    .setConferenceSolutionKey(
                        new ConferenceSolutionKey()
                            .setType("hangoutsMeet")
                    )
            );

        Event event = new Event()
            .setId(eventId)
            .setSummary("Sessão - Clínica DM")
            .setDescription("Atendimento agendado pela Clínica DM.")
            .setStart(startDateTime)
            .setEnd(endDateTime)
            .setAttendees(attendees)
            .setConferenceData(conferenceData)
            .setGuestsCanModify(false)
            .setGuestsCanInviteOthers(false)
            .setGuestsCanSeeOtherGuests(false)
            .setVisibility("private");

        try {

            return calendar.events()
                .insert("primary", event)
                .setConferenceDataVersion(1)
                .setSendUpdates("all")
                .execute();

        } catch (GoogleJsonResponseException e) {

            if (e.getStatusCode() == 409) {

                return calendar.events()
                    .get("primary", eventId)
                    .execute();
            }

            throw e;
        }
    }

    private DateTime convertToGoogleDateTime(
            OffsetDateTime dateTime) {

        String formatted = dateTime.format(
            DateTimeFormatter.ofPattern(
                "yyyy-MM-dd'T'HH:mm:ssXXX"
            )
        );

        return new DateTime(formatted);
    }

    private String extractMeetLink(Event event) {

        if (event.getHangoutLink() != null
                && !event.getHangoutLink().isBlank()) {

            return event.getHangoutLink();
        }

        ConferenceData conferenceData = event.getConferenceData();

        if (conferenceData == null
                || conferenceData.getEntryPoints() == null) {
            return null;
        }

        for (EntryPoint entryPoint : conferenceData.getEntryPoints()) {

            if ("video".equals(entryPoint.getEntryPointType())
                    && entryPoint.getUri() != null) {

                return entryPoint.getUri();
            }
        }

        return null;
    }
}
