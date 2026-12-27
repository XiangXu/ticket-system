package com.example.tickets.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

/** 需要真实 Oracle，默认跳过。设 ORACLE_TEST=true 并用 DB_URL、DB_USER、DB_PASSWORD 指定数据库。 */
@SpringBootTest
@Transactional
@EnabledIfEnvironmentVariable(named = "ORACLE_TEST", matches = "true")
class TicketRepositoryOracleTest {

    @Autowired
    TicketService service;

    @Autowired
    TicketRepository tickets;

    @Autowired
    JdbcClient jdbc;

    @Test
    void createsAndFindsTicket() {
        var created = service.create(new CreateTicketRequest("打印机坏了", "三楼卡纸", Priority.HIGH));

        assertThat(created.id()).isPositive();
        assertThat(created.title()).isEqualTo("打印机坏了");
        assertThat(created.description()).isEqualTo("三楼卡纸");
        assertThat(created.priority()).isEqualTo(Priority.HIGH);
        assertThat(created.status()).isEqualTo(TicketStatus.OPEN);
        assertThat(Duration.between(created.createdAt(), OffsetDateTime.now()).abs())
                .isLessThan(Duration.ofMinutes(5));
        assertThat(service.get(created.id())).isEqualTo(created);
    }

    /** 绕过 Spring Data 直接读列，确认 id、createdAt（含时区偏移）和枚举就是库里的值。 */
    @Test
    void returnsValuesStoredInDatabase() {
        var created = service.create(new CreateTicketRequest("t", "d", Priority.LOW));

        var row = jdbc.sql("SELECT id, priority, status, created_at FROM tickets WHERE id = :id")
                .param("id", created.id())
                .query((rs, rowNum) -> new Ticket(rs.getLong("id"), "t", "d",
                        Priority.valueOf(rs.getString("priority")),
                        TicketStatus.valueOf(rs.getString("status")),
                        rs.getObject("created_at", OffsetDateTime.class)))
                .single();
        assertThat(created).isEqualTo(row);
    }

    @Test
    void generatesNewIdForEachTicket() {
        var request = new CreateTicketRequest("t", "d", Priority.MEDIUM);

        assertThat(service.create(request).id()).isNotEqualTo(service.create(request).id());
    }

    @Test
    void returnsEmptyWhenTicketDoesNotExist() {
        assertThat(tickets.findById(-1L)).isEmpty();
        assertThatThrownBy(() -> service.get(-1)).isInstanceOf(TicketNotFoundException.class);
    }
}
