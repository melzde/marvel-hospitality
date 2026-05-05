package com.marvelhospitality.reservation.scheduler;

import com.marvelhospitality.reservation.domain.PaymentMethod;
import com.marvelhospitality.reservation.domain.ReservationEntity;
import com.marvelhospitality.reservation.domain.ReservationStatus;
import com.marvelhospitality.reservation.domain.RoomSegment;
import com.marvelhospitality.reservation.repository.ReservationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class UnpaidReservationCancellationJobTest {

    @Autowired
    private UnpaidReservationCancellationJob job;

    @Autowired
    private ReservationRepository repository;

    @Test
    void unpaidReservationCancellationJob() {
        var entity1 = new ReservationEntity("Customer1", 101, LocalDate.now(), LocalDate.now().plusDays(1), RoomSegment.SMALL,
                PaymentMethod.BANK_TRANSFER, "", ReservationStatus.PENDING_PAYMENT, LocalDateTime.now());
        var entity2 = new ReservationEntity("Customer2", 102, LocalDate.now().plusDays(5), LocalDate.now().plusDays(10), RoomSegment.SMALL,
                PaymentMethod.BANK_TRANSFER, "", ReservationStatus.PENDING_PAYMENT, LocalDateTime.now());
        repository.saveAll(List.of(entity1, entity2));

        job.cancelUnpaidReservations();

        var result = repository.findAll();
        var first = result.stream().filter(r->r.getRoomNumber() == 101).findFirst();
        var second = result.stream().filter(r->r.getRoomNumber() == 102).findFirst();

        assertTrue(first.isPresent() &&  second.isPresent());
        assertEquals(ReservationStatus.CANCELLED, first.get().getReservationStatus());
        assertEquals(ReservationStatus.PENDING_PAYMENT, second.get().getReservationStatus());
    }
}