package dev.freddy.turno;

import java.time.*;
import java.util.*;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
class Schedule {
    private final Bookings bookings;
    private final Clock clock = Clock.system(ZoneId.of("America/Lima"));

    Schedule(Bookings bookings) {
        this.bookings = bookings;
    }

    private void check(String room, LocalDate date) {
        var today = LocalDate.now(clock);
        if (!Set.of("A","B","C").contains(room) || date.isBefore(today) || date.isAfter(today.plusDays(30))) {
            throw new ResponseStatusException(BAD_REQUEST, "Sala o fecha fuera del rango");
        }
    }

    List<Integer> available(String room, LocalDate date) {
        check(room, date);
        var occupied = bookings.findByRoomAndDate(room, date).stream().map(b -> b.slot).toList();
        var now = LocalDateTime.now(clock);
        return IntStream.range(8, 20).filter(hour -> date.atTime(hour, 0).isAfter(now))
                .boxed().filter(hour -> !occupied.contains(hour)).toList();
    }

    @Transactional
    UUID reserve(String room, LocalDate date, int hour) {
        check(room, date);
        if (hour < 8 || hour >= 20 || !date.atTime(hour, 0).isAfter(LocalDateTime.now(clock))) {
            throw new ResponseStatusException(BAD_REQUEST, "Hora inválida");
        }
        // La restricción única decide entre dos peticiones simultáneas.
        return bookings.saveAndFlush(new Booking(room, date, hour)).ticket;
    }

    @Transactional
    void cancel(UUID ticket) {
        if (bookings.deleteByTicket(ticket) == 0) throw new ResponseStatusException(NOT_FOUND);
    }
}
