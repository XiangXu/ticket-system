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

    private static final OffsetDateTime CREATED_AT = OffsetDateTime.parse("2026-01-02T03:04:05.678Z");
    private static final TicketEntity STORED = new TicketEntity(
            1L, "t", "d", Priority.HIGH, TicketStatus.OPEN, CREATED_AT);
    private static final Ticket TICKET = new Ticket(
            1, "t", "d", Priority.HIGH, TicketStatus.OPEN, CREATED_AT);

    @Mock
    TicketRepository tickets;

    @InjectMocks
    TicketService service;

    /** 只有新实体状态为 OPEN 且不带 id 和 createdAt 时 mock 才返回；createdAt 须来自重新查询。 */
    @Test
    void createsTicketAsOpen() {
        when(tickets.save(new TicketEntity(null, "t", "d", Priority.HIGH, TicketStatus.OPEN, null)))
                .thenReturn(new TicketEntity(1L, "t", "d", Priority.HIGH, TicketStatus.OPEN, null));
        when(tickets.findById(1L)).thenReturn(Optional.of(STORED));

        assertThat(service.create(new CreateTicketRequest("t", "d", Priority.HIGH))).isEqualTo(TICKET);
    }

    @Test
    void returnsTicket() {
        when(tickets.findById(1L)).thenReturn(Optional.of(STORED));

        assertThat(service.get(1)).isEqualTo(TICKET);
    }

    @Test
    void throwsWhenTicketDoesNotExist() {
        when(tickets.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(99))
                .isInstanceOf(TicketNotFoundException.class)
                .hasMessage("工单 99 不存在");
    }
}
