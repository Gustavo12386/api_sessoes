package com.example.apisessoes.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.apisessoes.entities.Coupon;
import com.example.apisessoes.dto.patient.PaymentApprovedEvent;
import com.example.apisessoes.entities.Payment;
import com.example.apisessoes.repositories.AppointmentRepository;
import com.example.apisessoes.repositories.CouponRepository;
import com.example.apisessoes.repositories.PaymentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentApprovalService {
    private final PaymentRepository paymentRepository;
    private final CouponRepository couponRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final AppointmentRepository appointmentRepository;

    @Transactional
    public void updatePaymentStatus(
            String mercadoPagoId,
            String externalReference,
            String mercadoPagoStatus,
            BigDecimal transactionAmount) {

        Payment payment = paymentRepository
            .findByExternalReferenceForUpdate(externalReference)
            .orElseThrow(() -> new IllegalArgumentException(
                "Pagamento não encontrado: " + externalReference
            ));

        if (transactionAmount == null ||
            transactionAmount.compareTo(payment.getFinalAmount()) != 0) {

            throw new IllegalStateException(
                "O valor retornado pelo Mercado Pago não corresponde "
                + "ao valor esperado."
            );
        }

        if (payment.getMercadoPagoPaymentId() != null && !payment.getMercadoPagoPaymentId().equals(mercadoPagoId)) {

            throw new IllegalStateException(
                "O pagamento já está associado a outro ID do Mercado Pago."
            );
        }

        boolean alreadyApproved = "APPROVED".equalsIgnoreCase(payment.getStatus());

        if (alreadyApproved) {
            System.out.println(
                "Pagamento já aprovado. Ignorando atualização posterior."
            );
            return;
        }

        String status = mercadoPagoStatus.toLowerCase(Locale.ROOT);

        payment.setMercadoPagoPaymentId(mercadoPagoId);
        System.out.println(
            "Buscando pagamento com externalReference: " + externalReference
        );

        switch (status) {

            case "approved" -> {

                payment.setStatus("APPROVED");

                if (!alreadyApproved) {

                    incrementCouponUsage(payment);

                    List<UUID> appointmentIds =
                    appointmentRepository.findIdsByPaymentId(payment.getId());

                    eventPublisher.publishEvent(
                        new PaymentApprovedEvent(
                            payment.getId(),
                            payment.getInformation().getId(),
                            appointmentIds
                        )
                    );
                }
            }

            case "pending", "in_process", "authorized" -> {

                if (!alreadyApproved) {
                    payment.setStatus("PENDING");
                }
            }

            case "rejected" ->
                payment.setStatus("REJECTED");

            case "cancelled" ->
                payment.setStatus("CANCELLED");

            case "refunded" ->
                payment.setStatus("REFUNDED");

            case "charged_back" ->
                payment.setStatus("CHARGED_BACK");

            default ->
                payment.setStatus("UNKNOWN");
        }

        paymentRepository.save(payment);
    }

      private void incrementCouponUsage(Payment payment) {

        if (payment.getCouponCode() == null ||
            payment.getCouponCode().isBlank()) {
            return;
        }

        Coupon coupon = couponRepository
            .findByCouponCode(payment.getCouponCode())
            .orElseThrow(() -> new IllegalStateException(
                "Cupom não encontrado: " + payment.getCouponCode()
            ));

        coupon.setUsesCount(coupon.getUsesCount() + 1);

        couponRepository.save(coupon);
    }

    
    @Transactional
    public void updateMerchantOrderId(
            String externalReference,
            String orderId) {

        Payment payment = paymentRepository
            .findByExternalReferenceForUpdate(externalReference)
            .orElseThrow(() -> new IllegalArgumentException(
                "Pagamento não encontrado: " + externalReference
            ));

        payment.setMercadoPagoOrderId(orderId);

        paymentRepository.save(payment);
    }

}
