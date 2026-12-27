package com.example.tickets.ticket;

import java.time.OffsetDateTime;

public record Ticket(
        long id,
        String title,
        String description,
        Priority priority,
        TicketStatus status,
        OffsetDateTime createdAt) {
}
