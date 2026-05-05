package com.marvelhospitality.reservation.service;

import com.marvelhospitality.reservation.client.CreditCardPaymentClient;
import com.marvelhospitality.reservation.domain.PaymentMethod;
import com.marvelhospitality.reservation.domain.ReservationEntity;
import com.marvelhospitality.reservation.domain.ReservationStatus;
import com.marvelhospitality.reservation.dto.ReservationRequest;
import com.marvelhospitality.reservation.dto.ReservationResponse;
import com.marvelhospitality.reservation.exception.CreditCardPaymentFailedException;
import com.marvelhospitality.reservation.repository.ReservationRepository;
import com.marvelhospitality.reservation.repository.RoomLockRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ReservationService {
    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);
    private final ReservationRepository reservationRepository;
    private final ReservationValidationService validationService;
    private final RoomLockRepository roomLock;
    private final CreditCardPaymentClient creditCardPaymentClient;

    public ReservationService(
            ReservationRepository reservationRepository,
            ReservationValidationService validationService,
            RoomLockRepository roomLock,
            CreditCardPaymentClient creditCardPaymentClient) {
        this.reservationRepository = reservationRepository;
        this.validationService = validationService;
        this.roomLock = roomLock;
        this.creditCardPaymentClient = creditCardPaymentClient;
    }

    /**
     * Creates reservation based on a request
     * @param request Reservation request
     * @return Saved reservation entity
     */
    @Transactional
    public ReservationEntity createReservation(ReservationRequest request) {
        roomLock.lockRoom(request.roomNumber());
        validationService.validateRequest(request);
        var reservation = mapReservation(request);
        log.info("Creating reservation {}: {}", reservation.getReservationCode(), request);
        return reservationRepository.save(reservation);
    }

    /**
     * Verify payment status for credit card payment and prepare response
     * @param reservation Reservation entity
     * @return Reservation response
     */
    @Retryable(excludes = CreditCardPaymentFailedException.class, maxRetries = 3, delay = 100)
    public ReservationResponse confirmReservation(ReservationEntity reservation) {
        if(reservation.getPaymentMethod() == PaymentMethod.CREDIT_CARD){
            var paymentConfirmed = creditCardPaymentClient.isPaymentConfirmed(reservation.getPaymentReference());
            if(paymentConfirmed){
                log.info("Credit card payment for reservation {} confirmed", reservation.getReservationCode());
                reservation.setReservationStatus(ReservationStatus.CONFIRMED);
                reservationRepository.save(reservation);
            } else {
                log.info("Credit card payment for reservation {} failed", reservation.getReservationCode());
                reservationRepository.delete(reservation);
                throw new CreditCardPaymentFailedException();
            }
        }

        return new ReservationResponse(reservation.getReservationCode(), reservation.getReservationStatus());
    }

    /**
     * Map reservation details from the request to reservation entity
     * @param request Reservation request
     * @return Reservation entity
     */
    private ReservationEntity mapReservation(ReservationRequest request) {
        return new  ReservationEntity(
            request.customerName(),
            request.roomNumber(),
            request.startDate(),
            request.endDate(),
            request.roomSegment(),
            request.paymentMethod(),
            request.paymentReference(),
            getInitialReservationStatus(request.paymentMethod()),
            LocalDateTime.now()
        );

    }

    /**
     * Get initial reservation status based on payment method
     * @param paymentMethod Payment method
     * @return reservation status
     */
    private ReservationStatus getInitialReservationStatus(PaymentMethod paymentMethod) {
        return switch (paymentMethod) {
            case CASH -> ReservationStatus.CONFIRMED;
            case BANK_TRANSFER, CREDIT_CARD -> ReservationStatus.PENDING_PAYMENT;
        };
    }

}
