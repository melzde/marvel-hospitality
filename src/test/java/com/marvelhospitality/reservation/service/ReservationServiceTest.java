package com.marvelhospitality.reservation.service;

import com.marvelhospitality.reservation.client.CreditCardPaymentClient;
import com.marvelhospitality.reservation.domain.PaymentMethod;
import com.marvelhospitality.reservation.domain.ReservationEntity;
import com.marvelhospitality.reservation.domain.ReservationStatus;
import com.marvelhospitality.reservation.domain.RoomSegment;
import com.marvelhospitality.reservation.dto.ReservationRequest;
import com.marvelhospitality.reservation.exception.CreditCardPaymentFailedException;
import com.marvelhospitality.reservation.repository.ReservationRepository;
import com.marvelhospitality.reservation.repository.RoomLockRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservationServiceTest {
    private final ReservationRepository reservationRepository = mock();
    private final ReservationValidationService validationService = mock();
    private final RoomLockRepository roomLock = mock();
    private final CreditCardPaymentClient creditCardPaymentClient = mock();
    private final ReservationService service = new ReservationService(
            reservationRepository, validationService,  roomLock, creditCardPaymentClient);

    @Test
    public void createReservation() {
        service.createReservation(new ReservationRequest("User", 100, LocalDate.now(), LocalDate.now().plusDays(1),
                RoomSegment.SMALL, PaymentMethod.CASH, null));

        verify(roomLock, times(1)).lockRoom(any());
        verify(validationService, times(1)).validateRequest(any());
        verify(reservationRepository, times(1)).save(any());
    }

    @Test
    public void confirmReservationCash(){
        var entity = new ReservationEntity("User", 100, LocalDate.now(), LocalDate.now().plusDays(1),
                RoomSegment.SMALL, PaymentMethod.CASH, null, ReservationStatus.CONFIRMED, LocalDateTime.now());
        var result = service.confirmReservation(entity);

        assertEquals(entity.getReservationCode(), result.reservationId());
        assertEquals(entity.getReservationStatus(), result.reservationStatus());
        verify(creditCardPaymentClient, never()).isPaymentConfirmed(any());
    }

    @Test
    public void confirmReservationCreditCardConfirm(){
        var entity = new ReservationEntity("User", 100, LocalDate.now(), LocalDate.now().plusDays(1),
                RoomSegment.SMALL, PaymentMethod.CREDIT_CARD, null, ReservationStatus.PENDING_PAYMENT, LocalDateTime.now());
        when(creditCardPaymentClient.isPaymentConfirmed(any())).thenReturn(true);
        var result = service.confirmReservation(entity);

        assertEquals(entity.getReservationCode(), result.reservationId());
        assertEquals(ReservationStatus.CONFIRMED, result.reservationStatus());
        verify(creditCardPaymentClient, times(1)).isPaymentConfirmed(any());
        verify(reservationRepository, times(1)).save(any());
    }

    @Test
    public void confirmReservationCreditCardError(){
        var entity = new ReservationEntity("User", 100, LocalDate.now(), LocalDate.now().plusDays(1),
                RoomSegment.SMALL, PaymentMethod.CREDIT_CARD, null, ReservationStatus.PENDING_PAYMENT, LocalDateTime.now());
        when(creditCardPaymentClient.isPaymentConfirmed(any())).thenReturn(false);
        assertThrows(CreditCardPaymentFailedException.class, () -> service.confirmReservation(entity));

        verify(creditCardPaymentClient, times(1)).isPaymentConfirmed(any());
        verify(reservationRepository, times(1)).delete(any());
    }
}
