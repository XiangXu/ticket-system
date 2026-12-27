package com.example.tickets.ticket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository tickets;

    /** 仓库层插入后会再查一次，两步放在同一个事务里。 */
    @Transactional
    public Ticket create(CreateTicketRequest request) {
        var ticket = tickets.create(
                request.title(), request.description(), request.priority(), TicketStatus.OPEN);
        log.info("已创建工单 {}", ticket.id());
        return ticket;
    }

    public Ticket get(long id) {
        return tickets.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
    }
}
