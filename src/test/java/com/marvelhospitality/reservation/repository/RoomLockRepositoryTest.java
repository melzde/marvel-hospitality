package com.marvelhospitality.reservation.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@ActiveProfiles("test")
class RoomLockRepositoryTest {

    @Autowired
    private RoomLockRepository repository;

    @Test
    public void lockRoomTest() {
        var lock = repository.lockRoom(101).orElse(null);
        assertNotNull(lock);
    }
}
