package com.marvelhospitality.reservation.repository;

import com.marvelhospitality.reservation.domain.PaymentMethod;
import com.marvelhospitality.reservation.domain.ReservationEntity;
import com.marvelhospitality.reservation.domain.ReservationStatus;
import com.marvelhospitality.reservation.domain.RoomSegment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class ReservationRepositoryTest {

    @Autowired
    private ReservationRepository repository;

    @Test
    public void existsOverlappingReservation(){
        var date = LocalDate.now();
        var confirmed = createReservation(200, date, PaymentMethod.CASH, ReservationStatus.CONFIRMED);
        var canceled = createReservation(200, date.plusDays(10), PaymentMethod.CASH, ReservationStatus.CANCELLED);

        repository.saveAll(List.of(confirmed, canceled));

        // same room, overlapping date
        assertTrue(repository.existsOverlappingReservation(200, date, date.plusDays(1)));
        assertTrue(repository.existsOverlappingReservation(200, date.minusDays(5), date.plusDays(15)));
        assertTrue(repository.existsOverlappingReservation(200, date.plusDays(1), date.plusDays(2)));

        // different room
        assertFalse(repository.existsOverlappingReservation(400, date, date.plusDays(1)));

        // canceled reservation
        assertFalse(repository.existsOverlappingReservation(200, date.plusDays(10), date.plusDays(11)));

    }

    @Test
    public void findPendingBankTransfersBefore(){
        var valid = createReservation(100, LocalDate.now(), PaymentMethod.BANK_TRANSFER, ReservationStatus.PENDING_PAYMENT);
        var outsideDateRange = createReservation(101, LocalDate.now().plusDays(10), PaymentMethod.BANK_TRANSFER, ReservationStatus.PENDING_PAYMENT);
        var wrongPaymentMethod = createReservation(102, LocalDate.now(), PaymentMethod.CASH, ReservationStatus.PENDING_PAYMENT);
        var wrongStatus = createReservation(103, LocalDate.now(), PaymentMethod.BANK_TRANSFER, ReservationStatus.CONFIRMED);

        repository.saveAll(List.of(valid, outsideDateRange, wrongPaymentMethod, wrongStatus));

        var reservations = repository.findPendingBankTransfersBefore(LocalDate.now());
        assertEquals(1, reservations.size());
        assertEquals(valid, reservations.getFirst());
    }

    private ReservationEntity createReservation(int roomNumber, LocalDate startDate, PaymentMethod paymentMethod, ReservationStatus  reservationStatus){
        return new ReservationEntity(
            "Test user",
            roomNumber,
            startDate,
            startDate.plusDays(5),
            RoomSegment.MEDIUM,
            paymentMethod,
            "Payment",
            reservationStatus,
            LocalDateTime.now()
        );
    }
}
