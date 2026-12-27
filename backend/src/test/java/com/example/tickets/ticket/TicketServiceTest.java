package com.example.tickets.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    private static final Ticket TICKET = new Ticket(
            1, "t", "d", Priority.HIGH, TicketStatus.OPEN, OffsetDateTime.parse("2026-01-02T03:04:05.678Z"));

    @Mock
    TicketRepository tickets;

    @InjectMocks
    TicketService service;

    /** 只有状态为 OPEN 时 mock 才返回工单。 */
    @Test
    void createsTicketAsOpen() {
        when(tickets.create("t", "d", Priority.HIGH, TicketStatus.OPEN)).thenReturn(TICKET);

        assertThat(service.create(new CreateTicketRequest("t", "d", Priority.HIGH))).isEqualTo(TICKET);
    }

    @Test
    void returnsTicket() {
        when(tickets.findById(1)).thenReturn(Optional.of(TICKET));

        assertThat(service.get(1)).isEqualTo(TICKET);
    }

    @Test
    void throwsWhenTicketDoesNotExist() {
        when(tickets.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(99))
                .isInstanceOf(TicketNotFoundException.class)
                .hasMessage("工单 99 不存在");
    }
}
