package com.marvelhospitality.reservation.service;

import com.marvelhospitality.reservation.domain.PaymentMethod;
import com.marvelhospitality.reservation.domain.RoomSegment;
import com.marvelhospitality.reservation.dto.ReservationRequest;
import com.marvelhospitality.reservation.exception.ValidationException;
import com.marvelhospitality.reservation.repository.ReservationRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ReservationValidationServiceTest {

    private final ReservationRepository repository = Mockito.mock();
    private final ReservationValidationService service = new ReservationValidationService(repository);


    @Test
    public void validateReservationTest() {
        when(repository.existsOverlappingReservation(ArgumentMatchers.anyInt(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(false);
        // zero days booking
        assertThrows(ValidationException.class, () -> service.validateRequest(createRequest(LocalDate.now(), LocalDate.now())));
        // end date before start date
        assertThrows(ValidationException.class, () -> service.validateRequest(createRequest(LocalDate.now(), LocalDate.now().minusDays(1))));
        // more than 30 days
        assertThrows(ValidationException.class, () -> service.validateRequest(createRequest(LocalDate.now(), LocalDate.now().plusDays(40))));

        // valid request
        assertDoesNotThrow(() -> service.validateRequest(createRequest(LocalDate.now(), LocalDate.now().plusDays(1))));

        // overlapping with other booking
        when(repository.existsOverlappingReservation(ArgumentMatchers.anyInt(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(true);
        assertThrows(ValidationException.class, () -> service.validateRequest(createRequest(LocalDate.now(), LocalDate.now().plusDays(1))));
    }

    private ReservationRequest createRequest(LocalDate start, LocalDate end){
        return new ReservationRequest("Tester", 100, start, end, RoomSegment.MEDIUM, PaymentMethod.CASH, null);
    }
}
