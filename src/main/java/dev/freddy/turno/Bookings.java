package dev.freddy.turno;

import java.time.LocalDate;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

interface Bookings extends JpaRepository<Booking, UUID> {
    List<Booking> findByRoomAndDate(String room, LocalDate date);
    long deleteByTicket(UUID ticket);
}
