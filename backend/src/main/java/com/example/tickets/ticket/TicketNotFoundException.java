package com.example.tickets.ticket;

public class TicketNotFoundException extends RuntimeException {

    public TicketNotFoundException(long id) {
        super("工单 " + id + " 不存在");
    }
}
