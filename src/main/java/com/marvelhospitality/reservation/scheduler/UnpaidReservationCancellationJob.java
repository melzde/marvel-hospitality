package com.marvelhospitality.reservation.scheduler;

import com.marvelhospitality.reservation.domain.ReservationEntity;
import com.marvelhospitality.reservation.domain.ReservationStatus;
import com.marvelhospitality.reservation.repository.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
public class UnpaidReservationCancellationJob {

    private static final Logger log = LoggerFactory.getLogger(UnpaidReservationCancellationJob.class);
    private final ReservationRepository repository;

    public UnpaidReservationCancellationJob(ReservationRepository repository) {
        this.repository = repository;
    }

    @Scheduled(cron = "${marvel.job.cancel-unpaid-reservations.cron}")
    @Transactional
    public void cancelUnpaidReservations() {
        LocalDate cutoff = LocalDate.now().plusDays(2);
        var cancelledReservations = repository.findPendingBankTransfersBefore(cutoff);
        if(!cancelledReservations.isEmpty()) {
            log.info("Cancelling unpaid reservations: {}", cancelledReservations.stream().map(ReservationEntity::getPaymentReference));
            cancelledReservations.forEach(r -> r.setReservationStatus(ReservationStatus.CANCELLED));
        }
    }

}
