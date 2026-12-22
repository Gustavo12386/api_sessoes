package com.example.apisessoes.repositories;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.apisessoes.entities.Appointment;


import jakarta.persistence.LockModeType;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
	 boolean existsByHour_HourId(UUID hourId);
	 List<Appointment> findByPatient_Id(UUID patientId);
	 List<Appointment> findByDate_DateId(UUID dateId);
	 @Query("""
		        SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END
		        FROM Appointment a
		        WHERE a.date_scheduled = :date
		        AND a.scheduled_hour = :hour
		    """)
		    boolean existsScheduledAppointment(
		        @Param("date") LocalDate date,
		        @Param("hour") LocalTime hour
		    );
	 List<Appointment> findByPatient_Email(String email);
	 Optional<Appointment> findByAppointmentIdAndPatient_Email(
			    UUID appointmentId,
			    String email
	 );
       @Query("""
	        SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END
	        FROM Appointment a
	        WHERE a.especiality.especializationId = :especialityId
	        AND a.date_scheduled = :date
	        AND a.scheduled_hour = :hour
	    """)
	    boolean existsScheduledAppointment(
	        @Param("especialityId") UUID especialityId,
	        @Param("date") LocalDate date,
	        @Param("hour") LocalTime hour
	    );

		@Lock(LockModeType.PESSIMISTIC_WRITE)
		@Query("""
			SELECT a
			FROM Appointment a
			JOIN FETCH a.especiality
			WHERE a.appointmentId = :id
		""")
		Optional<Appointment> findByIdForUpdate(@Param("id") UUID id);

		@Query("""
			SELECT a
			FROM Appointment a
			JOIN FETCH a.especiality
			JOIN FETCH a.patient
			JOIN FETCH a.date
			JOIN FETCH a.hour
			WHERE a.appointmentId = :id
		""")
		Optional<Appointment> findAppointmentWithDetails(
				@Param("id") UUID appointmentId
		);
		List<Appointment> findByPatient_IdAndPaymentIsNull(UUID patientId);
		@Query("""
			SELECT a.appointmentId
			FROM Appointment a
			WHERE a.payment.id = :paymentId
		""")
		List<UUID> findIdsByPaymentId(@Param("paymentId") UUID paymentId);
		
}
