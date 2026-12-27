package com.example.tickets.ticket;

import java.time.OffsetDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A row in the tickets table. The database generates id and createdAt, so both are null on a new entity.
 * Spring Data quotes an explicit table name and keeps its case, so it must be uppercase as stored in Oracle.
 */
@Table("TICKETS")
record TicketEntity(
        @Id Long id,
        String title,
        String description,
        Priority priority,
        TicketStatus status,
        @ReadOnlyProperty OffsetDateTime createdAt) {

    static TicketEntity open(String title, String description, Priority priority) {
        return new TicketEntity(null, title, description, priority, TicketStatus.OPEN, null);
    }
}
