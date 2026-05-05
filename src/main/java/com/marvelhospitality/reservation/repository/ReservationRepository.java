package com.marvelhospitality.reservation.repository;

import com.marvelhospitality.reservation.domain.ReservationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<ReservationEntity, Long> {

    @Query("""
        SELECT count(r) > 0
        FROM ReservationEntity r
        WHERE r.roomNumber = :roomNumber
          AND r.reservationStatus != ReservationStatus.CANCELLED
          AND r.startDate < :endDate
          AND r.endDate > :startDate
    """)
    boolean existsOverlappingReservation(
        @Param("roomNumber") Integer roomNumber,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );


    @Query("""
        SELECT r FROM ReservationEntity r
        WHERE r.reservationStatus = ReservationStatus.PENDING_PAYMENT
          AND r.paymentMethod = PaymentMethod.BANK_TRANSFER
          AND r.startDate <= :cutoff
    """)
    List<ReservationEntity> findPendingBankTransfersBefore(
            @Param("cutoff") LocalDate cutoff);
}
