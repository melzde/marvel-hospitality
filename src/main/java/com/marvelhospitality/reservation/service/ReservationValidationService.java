package com.marvelhospitality.reservation.service;

import com.marvelhospitality.reservation.dto.ReservationRequest;
import com.marvelhospitality.reservation.exception.ValidationException;
import com.marvelhospitality.reservation.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;

@Service
public class ReservationValidationService {
    private final ReservationRepository repository;
    public ReservationValidationService(ReservationRepository repository) {
        this.repository = repository;
    }

    /**
     * Validate request
     * @param request Request to be validated
     */
    public void validateRequest(ReservationRequest request) {
        validateDurationIsAtLeastOneDay(request);
        validateDurationIsAtMost30Days(request);
        validateRoomNotBooked(request);
    }

    /**
     * Throws exception in case room is already booked
     * @param request Request to be validated
     */
    private void validateRoomNotBooked(ReservationRequest request) {
        if(repository.existsOverlappingReservation(request.roomNumber(), request.startDate(), request.endDate())) {
            throw new ValidationException("Room is already booked in that date range");
        }
    }

    /**
     * Verify that duration is at least one day
     * @param request Request to be validated
     */
    private void validateDurationIsAtLeastOneDay(ReservationRequest request) {
        if(!request.endDate().isAfter(request.startDate())) {
            throw new ValidationException("Date range must be at least 1 day");
        }
    }

    /**
     * Verify that duration is at most 30 days
     * @param request Request to be validated
     */
    private void validateDurationIsAtMost30Days(ReservationRequest request) {
        if(ChronoUnit.DAYS.between(request.startDate(), request.endDate()) > 30) {
            throw new ValidationException("Date range must be at most 30 days");
        }
    }
}
