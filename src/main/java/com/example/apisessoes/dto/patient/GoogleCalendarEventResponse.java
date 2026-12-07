package com.example.apisessoes.dto.patient;

public record GoogleCalendarEventResponse(
	    String eventId,
	    String htmlLink,
	    String meetLink,
	    String conferenceStatus
	) {
}
