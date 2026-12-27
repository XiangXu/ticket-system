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

    /** Queries tickets rather than DUAL to also confirm that the migrations have run. */
    public boolean isUp() {
        try {
            jdbc.sql("SELECT COUNT(*) FROM tickets").query(Long.class).single();
            return true;
        } catch (DataAccessException e) {
            return false;
        }
    }
}
