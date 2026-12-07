package com.example.apisessoes.repositories;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.apisessoes.entities.Payment;

import jakarta.persistence.LockModeType;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID>{
	Optional<Payment> findByExternalReference(String externalReference);
    Optional<Payment> findByMercadoPagoPaymentId(String mercadoPagoPaymentId);
    @Query("""
            SELECT p
            FROM Payment p
            JOIN FETCH p.information i
            ORDER BY p.createdAt DESC
        """)
    List<Payment> findAllWithPatient();
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT DISTINCT p
        FROM Payment p
        JOIN FETCH p.information
        LEFT JOIN FETCH p.appointments
        WHERE p.externalReference = :externalReference
    """)
    Optional<Payment> findByExternalReferenceForUpdate(
        @Param("externalReference") String externalReference
    );
   
}
