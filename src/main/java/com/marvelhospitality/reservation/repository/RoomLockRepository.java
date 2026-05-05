package com.marvelhospitality.reservation.repository;

import com.marvelhospitality.reservation.domain.RoomLockEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RoomLockRepository extends JpaRepository<RoomLockEntity, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from RoomLockEntity r where r.roomNumber = :roomNumber")
    Optional<RoomLockEntity> lockRoom(@Param("roomNumber") Integer roomNumber);
}
