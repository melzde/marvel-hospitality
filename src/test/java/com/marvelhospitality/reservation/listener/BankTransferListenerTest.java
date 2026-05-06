package com.marvelhospitality.reservation.listener;

import com.marvelhospitality.reservation.domain.*;
import com.marvelhospitality.reservation.exception.ReservationNotFoundException;
import com.marvelhospitality.reservation.exception.ValidationException;
import com.marvelhospitality.reservation.repository.ReservationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
class BankTransferListenerTest {

    @Autowired
    private ReservationRepository repository;
    @Autowired
    private BankTransferListener listener;

    @Test
    void confirmPayment(){
        ReservationEntity reservation = repository.save(new ReservationEntity("Test", 204, LocalDate.now(), LocalDate.now().plusDays(1),
                RoomSegment.SMALL, PaymentMethod.BANK_TRANSFER, "Payment-125", ReservationStatus.PENDING_PAYMENT, LocalDateTime.now()));
        BankTransferPaymentEvent event = new BankTransferPaymentEvent("9057331", "80-1500-488", BigDecimal.valueOf(25),
                "1967051374 "+reservation.getReservationCode());
        listener.listen(event);

        var saved = repository.findById(reservation.getId());
        assertTrue(saved.isPresent());
        assertEquals(ReservationStatus.CONFIRMED, saved.get().getReservationStatus());
    }

    @Test
    void reservationNotFound(){
        BankTransferPaymentEvent event = new BankTransferPaymentEvent("9057331", "80-1500-488", BigDecimal.valueOf(25),
                "1967051374 P900001");
        assertThrows(ReservationNotFoundException.class, ()->listener.listen(event));
    }

    @Test
    void invalidStatus(){
        ReservationEntity reservation = repository.save(new ReservationEntity("Test", 204, LocalDate.now(), LocalDate.now().plusDays(1),
                RoomSegment.SMALL, PaymentMethod.BANK_TRANSFER, "Payment-125", ReservationStatus.CONFIRMED, LocalDateTime.now()));
        BankTransferPaymentEvent event = new BankTransferPaymentEvent("9057331", "80-1500-488", BigDecimal.valueOf(25),
                "1967051374 "+reservation.getReservationCode());
        assertThrows(ValidationException.class, ()->listener.listen(event));
    }

    @Test
    void invalidPaymentMethod(){
        ReservationEntity reservation = repository.save(new ReservationEntity("Test", 204, LocalDate.now(), LocalDate.now().plusDays(1),
                RoomSegment.SMALL, PaymentMethod.CREDIT_CARD, "Payment-125", ReservationStatus.PENDING_PAYMENT, LocalDateTime.now()));
        BankTransferPaymentEvent event = new BankTransferPaymentEvent("9057331", "80-1500-488", BigDecimal.valueOf(25),
                "1967051374 "+reservation.getReservationCode());
        assertThrows(ValidationException.class, ()->listener.listen(event));
    }

}