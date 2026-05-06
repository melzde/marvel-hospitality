package com.marvelhospitality.reservation.listener;

import com.marvelhospitality.reservation.domain.BankTransferPaymentEvent;
import com.marvelhospitality.reservation.domain.PaymentMethod;
import com.marvelhospitality.reservation.domain.ReservationEntity;
import com.marvelhospitality.reservation.domain.ReservationStatus;
import com.marvelhospitality.reservation.exception.ReservationNotFoundException;
import com.marvelhospitality.reservation.exception.ValidationException;
import com.marvelhospitality.reservation.repository.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class BankTransferListener {
    private static final Logger log = LoggerFactory.getLogger(BankTransferListener.class);
    private final ReservationRepository repository;
    public BankTransferListener(ReservationRepository repository) {
        this.repository = repository;
    }

    /**
     * Consume and process bank transfer details.
     * @param message Message
     */
    @KafkaListener(
            topics = "${marvel.kafka.bank-transfer.topic}",
            groupId = "${marvel.kafka.bank-transfer.groupid}",
            containerFactory = "bankTransferKafkaContainerFactory"
    )
    public void listen(@Payload BankTransferPaymentEvent message) {
        String reservationId = message.getReservationId();
        Long id = Long.parseLong(reservationId.substring(1));
        log.info("Received Bank Transfer Event for {} ", reservationId);

        var reservation = repository.findById(id);
        validateReservation(reservation);
        reservation.get().setReservationStatus(ReservationStatus.CONFIRMED);
        repository.save(reservation.get());
    }

    private void validateReservation(Optional<ReservationEntity> reservation){
        if (reservation.isEmpty()) {
            log.error("Reservation not found");
            throw new ReservationNotFoundException();
        }

        if (reservation.get().getReservationStatus() != ReservationStatus.PENDING_PAYMENT){
            log.error("Invalid status ({}) of reservation {}", reservation.get().getReservationStatus(), reservation.get().getReservationCode());
            throw new ValidationException("Cannot confirm bank payment of reservation "+reservation.get().getReservationCode()+" as current status is "+reservation.get().getReservationStatus());
        }

        if (reservation.get().getPaymentMethod() != PaymentMethod.BANK_TRANSFER){
            log.error("Invalid payment type ({}) of reservation {}", reservation.get().getPaymentMethod(), reservation.get().getReservationCode());
            throw new ValidationException("Cannot confirm bank payment as reservation "+reservation.get().getReservationCode()+" due to wrong payment method: "+reservation.get().getPaymentMethod());
        }
    }
}
