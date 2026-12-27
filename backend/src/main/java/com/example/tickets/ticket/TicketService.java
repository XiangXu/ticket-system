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

    /** save 只回填 id，所以在同一个事务里再查一次，取得数据库生成的 createdAt。 */
    @Transactional
    public Ticket create(CreateTicketRequest request) {
        var saved = tickets.save(
                TicketEntity.open(request.title(), request.description(), request.priority()));
        var ticket = tickets.findById(saved.id()).map(TicketService::toTicket).orElseThrow();
        log.info("已创建工单 {}", ticket.id());
        return ticket;
    }

    public Ticket get(long id) {
        return tickets.findById(id)
                .map(TicketService::toTicket)
                .orElseThrow(() -> new TicketNotFoundException(id));
    }

    private static Ticket toTicket(TicketEntity entity) {
        return new Ticket(entity.id(), entity.title(), entity.description(),
                entity.priority(), entity.status(), entity.createdAt());
    }
}
