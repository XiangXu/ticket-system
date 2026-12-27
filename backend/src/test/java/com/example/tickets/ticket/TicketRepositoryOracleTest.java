package com.example.tickets.ticket;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/** 需要真实 Oracle，默认跳过。设 ORACLE_TEST=true 并用 DB_URL、DB_USER、DB_PASSWORD 指定数据库。 */
@SpringBootTest
@Transactional
@EnabledIfEnvironmentVariable(named = "ORACLE_TEST", matches = "true")
class TicketRepositoryOracleTest {

    @Autowired
    TicketRepository tickets;

    @Test
    void createsAndFindsTicket() {
        var created = tickets.create("打印机坏了", "三楼卡纸", Priority.HIGH, TicketStatus.OPEN);

        assertThat(created.id()).isPositive();
        assertThat(created.title()).isEqualTo("打印机坏了");
        assertThat(created.description()).isEqualTo("三楼卡纸");
        assertThat(created.priority()).isEqualTo(Priority.HIGH);
        assertThat(created.status()).isEqualTo(TicketStatus.OPEN);
        assertThat(Duration.between(created.createdAt(), OffsetDateTime.now()).abs())
                .isLessThan(Duration.ofMinutes(5));
        assertThat(tickets.findById(created.id())).contains(created);
    }

    @Test
    void returnsEmptyWhenTicketDoesNotExist() {
        assertThat(tickets.findById(-1)).isEmpty();
    }
}
