package dev.freddy.turno;

import java.time.LocalDate;
import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
class BookingApi {
    private final Schedule schedule;
    record Receipt(UUID ticket) {}

    BookingApi(Schedule schedule) { this.schedule = schedule; }

    @GetMapping("/availability")
    List<Integer> availability(@RequestParam String room, @RequestParam LocalDate date) {
        return schedule.available(room, date);
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    Receipt book(@RequestParam String room, @RequestParam LocalDate date, @RequestParam int hour) {
        return new Receipt(schedule.reserve(room, date, hour));
    }

    @DeleteMapping("/bookings")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void cancel(@RequestHeader("X-Booking-Ticket") UUID ticket) { schedule.cancel(ticket); }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail conflict() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "El turno ya está ocupado");
    }
}
