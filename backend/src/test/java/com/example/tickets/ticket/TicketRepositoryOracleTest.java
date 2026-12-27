package com.example.tickets.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Needs a real Oracle database; skipped unless ORACLE_TEST=true. Set DB_URL, DB_USER and DB_PASSWORD to choose it. */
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

    /** Reads the columns without Spring Data to confirm the stored id, enums and createdAt, including its offset. */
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

    /**
     * Both values exceed VARCHAR2's 4000 bytes. Without a test transaction, create commits, so the reads
     * run in separate transactions. The plain JDBC read checks the stored value without Spring Data.
     */
    @ParameterizedTest
    @ValueSource(strings = {"中", "\uD83D\uDE00"})
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void storesDescriptionAtMaxLength(String character) {
        var description = character.repeat(2000);
        var created = service.create(new CreateTicketRequest("t", description, Priority.LOW));

        try {
            var stored = jdbc.sql("SELECT description FROM tickets WHERE id = :id")
                    .param("id", created.id())
                    .query((rs, rowNum) -> rs.getString("description"))
                    .single();
            assertThat(stored).isEqualTo(description);
            assertThat(created.description()).isEqualTo(description);
            assertThat(service.get(created.id())).isEqualTo(created);
        } finally {
            tickets.deleteById(created.id());
        }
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
