package com.marvelhospitality.reservation.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "room_lock")
public class RoomLockEntity {
    @Id
    @Column(name = "room_number")
    private Integer roomNumber;


    public RoomLockEntity() {
    }

    public RoomLockEntity(Integer roomNumber) {
        this.roomNumber = roomNumber;
    }

    public Integer getRoomNumber() {
        return roomNumber;
    }
    public void setRoomNumber(Integer roomNumber) { this.roomNumber = roomNumber; }

}
