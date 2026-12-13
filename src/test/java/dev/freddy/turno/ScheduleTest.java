package dev.freddy.turno;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties="spring.datasource.url=jdbc:h2:mem:rooms")
class ScheduleTest {
    @Autowired Schedule service;
    final LocalDate date = LocalDate.now(ZoneId.of("America/Lima")).plusDays(2);

    @Test void cancellationReopensExactlyOneSlot() {
        var ticket = service.reserve("A", date, 10);
        assertFalse(service.available("A", date).contains(10));
        assertTrue(service.available("B", date).contains(10));
        assertThrows(DataIntegrityViolationException.class, () -> service.reserve("A", date, 10));
        service.cancel(ticket);
        assertTrue(service.available("A", date).contains(10));
        assertThrows(ResponseStatusException.class, () -> service.cancel(ticket));
    }

    @Test void noSundayAssumptionOrUnknownRooms() {
        assertEquals(12, service.available("C", date).size());
        assertThrows(ResponseStatusException.class, () -> service.available("D", date));
    }

    @Test void rejectsPastAndAfterHours() {
        assertThrows(ResponseStatusException.class, () -> service.reserve("A", date.minusDays(10), 10));
        assertThrows(ResponseStatusException.class, () -> service.reserve("A", date, 20));
    }
}
