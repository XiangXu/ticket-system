package com.example.tickets.migration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.oracle.OracleContainer;

/**
 * Runs the real V1 and V2 scripts against tickets that already exist when V2 starts.
 * Starts its own Oracle container, so it needs Docker and fails without it.
 */
class DescriptionToClobMigrationTest {

    /** VARCHAR2 holds at most 4000 bytes, so these are the longest descriptions V1 can contain. */
    private static final String CHINESE_3999_BYTES = "中".repeat(1333);
    private static final String MIXED_4000_BYTES = CHINESE_3999_BYTES + "a";
    private static final String EMOJI_4000_BYTES = "\uD83D\uDE00".repeat(1000);

    private static final List<NewTicket> EXISTING_TICKETS = List.of(
            new NewTicket("Printer broken", "Paper jam", "LOW", "OPEN", "2026-01-02T03:04:05.678Z"),
            new NewTicket("打印机坏了", "三楼卡纸", "MEDIUM", "IN_PROGRESS", "2026-02-03T04:05:06.789+08:00"),
            new NewTicket("Chinese", CHINESE_3999_BYTES, "HIGH", "RESOLVED", "2026-03-04T05:06:07.891-05:00"),
            new NewTicket("Mixed", MIXED_4000_BYTES, "LOW", "CLOSED", "2026-04-05T06:07:08.912+05:30"),
            new NewTicket("Emoji", EMOJI_4000_BYTES, "HIGH", "OPEN", "2026-05-06T07:08:09.123Z"));

    private static final OracleContainer ORACLE = new OracleContainer("gvenzl/oracle-free:23-slim-faststart")
            .withStartupTimeout(Duration.ofMinutes(3));

    private static JdbcClient jdbc;
    private static List<TicketRow> before;
    private static List<TicketRow> after;

    @BeforeAll
    static void migrateExistingTickets() {
        ORACLE.start();
        var dataSource = new DriverManagerDataSource(
                ORACLE.getJdbcUrl(), ORACLE.getUsername(), ORACLE.getPassword());
        jdbc = JdbcClient.create(dataSource);

        migrateTo(dataSource, "1");
        EXISTING_TICKETS.forEach(DescriptionToClobMigrationTest::insert);
        before = readTickets();
        migrateTo(dataSource, "2");
        after = readTickets();
    }

    @AfterAll
    static void stopOracle() {
        ORACLE.stop();
    }

    @Test
    void keepsExistingTicketsUnchanged() {
        assertThat(CHINESE_3999_BYTES.getBytes(StandardCharsets.UTF_8)).hasSize(3999);
        assertThat(MIXED_4000_BYTES.getBytes(StandardCharsets.UTF_8)).hasSize(4000);
        assertThat(EMOJI_4000_BYTES.getBytes(StandardCharsets.UTF_8)).hasSize(4000);

        assertThat(before).extracting(TicketRow::withoutId).containsExactlyElementsOf(EXISTING_TICKETS);
        assertThat(after).isEqualTo(before);
    }

    @Test
    void rejectsNullDescription() {
        assertThatThrownBy(() -> insert(new NewTicket("t", null, "LOW", "OPEN", "2026-01-01T00:00Z")))
                .rootCause()
                .hasMessageContaining("ORA-01400")
                .hasMessageContaining("\"DESCRIPTION\"");
    }

    private static void migrateTo(DriverManagerDataSource dataSource, String version) {
        var result = Flyway.configure()
                .dataSource(dataSource)
                .locations("filesystem:../db/migration")
                .target(version)
                .load()
                .migrate();
        assertThat(result.migrationsExecuted).isEqualTo(1);
        assertThat(result.targetSchemaVersion).isEqualTo(version);
    }

    /** Uses SQL because the repository only matches the latest schema and cannot set status or created_at. */
    private static void insert(NewTicket ticket) {
        jdbc.sql("""
                INSERT INTO tickets (title, description, priority, status, created_at)
                VALUES (:title, :description, :priority, :status, :createdAt)
                """)
                .param("title", ticket.title())
                .param("description", ticket.description())
                .param("priority", ticket.priority())
                .param("status", ticket.status())
                .param("createdAt", ticket.createdAt())
                .update();
    }

    private static List<TicketRow> readTickets() {
        return jdbc.sql("SELECT id, title, description, priority, status, created_at FROM tickets ORDER BY id")
                .query((rs, rowNum) -> new TicketRow(rs.getLong("id"), new NewTicket(
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("priority"),
                        rs.getString("status"),
                        rs.getObject("created_at", OffsetDateTime.class))))
                .list();
    }

    private record NewTicket(
            String title, String description, String priority, String status, OffsetDateTime createdAt) {

        NewTicket(String title, String description, String priority, String status, String createdAt) {
            this(title, description, priority, status, OffsetDateTime.parse(createdAt));
        }
    }

    private record TicketRow(long id, NewTicket withoutId) {
    }
}
