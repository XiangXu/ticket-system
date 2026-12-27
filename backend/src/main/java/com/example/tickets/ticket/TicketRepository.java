package com.example.tickets.ticket;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class TicketRepository {

    private final JdbcClient jdbc;

    public TicketRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** 插入后再查一次，createdAt 以数据库生成的值为准。 */
    @Transactional
    public Ticket create(String title, String description, Priority priority, TicketStatus status) {
        var keys = new GeneratedKeyHolder();
        jdbc.sql("""
                        INSERT INTO tickets (title, description, priority, status)
                        VALUES (:title, :description, :priority, :status)
                        """)
                .param("title", title)
                .param("description", description)
                .param("priority", priority.name())
                .param("status", status.name())
                // 必须指定列名，否则 Oracle 驱动返回的是 ROWID
                .update(keys, "id");
        return findById(keys.getKey().longValue()).orElseThrow();
    }

    public Optional<Ticket> findById(long id) {
        return jdbc.sql("""
                        SELECT id, title, description, priority, status, created_at
                        FROM tickets
                        WHERE id = :id
                        """)
                .param("id", id)
                .query(TicketRepository::mapRow)
                .optional();
    }

    private static Ticket mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Ticket(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("description"),
                Priority.valueOf(rs.getString("priority")),
                TicketStatus.valueOf(rs.getString("status")),
                rs.getObject("created_at", OffsetDateTime.class));
    }
}
