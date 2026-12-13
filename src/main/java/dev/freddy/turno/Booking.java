package dev.freddy.turno;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(uniqueConstraints=@UniqueConstraint(columnNames={"room","day_of_use","slot"}))
class Booking {
    @Id UUID ticket;
    @Column(nullable=false) String room;
    @Column(name="day_of_use",nullable=false) LocalDate date;
    @Column(nullable=false) int slot;

    protected Booking() {}

    Booking(String room, LocalDate date, int slot) {
        this.ticket = UUID.randomUUID();
        this.room = room;
        this.date = date;
        this.slot = slot;
    }
}
