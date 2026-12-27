package com.example.tickets.ticket;

public class TicketNotFoundException extends RuntimeException {

    public TicketNotFoundException(long id) {
        super("Ticket " + id + " not found");
    }
}
