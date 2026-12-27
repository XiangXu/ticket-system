package com.example.tickets.health;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
public class DatabaseProbe {

    private final JdbcClient jdbc;

    public DatabaseProbe(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** 查 tickets 表而不是 DUAL，这样能同时确认迁移已执行。 */
    public boolean isUp() {
        try {
            jdbc.sql("SELECT COUNT(*) FROM tickets").query(Long.class).single();
            return true;
        } catch (DataAccessException e) {
            return false;
        }
    }
}
