package com.example.tickets.ticket;

public record CreateTicketRequest(
        @RequiredText(max = 200) String title,
        @RequiredText(max = 2000) String description,
        Priority priority) {

    public CreateTicketRequest {
        if (priority == null) {
            priority = Priority.MEDIUM;
        }
    }
}
