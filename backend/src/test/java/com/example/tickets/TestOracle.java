package com.example.tickets;

import java.time.Duration;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.oracle.OracleContainer;

/**
 * The only Oracle container of a test run. It starts on first use, and Testcontainers removes it when the JVM exits.
 * Without Docker, every test that uses it fails.
 */
public final class TestOracle {

    private static final OracleContainer CONTAINER = new OracleContainer("gvenzl/oracle-free:23-slim-faststart")
            .withStartupTimeout(Duration.ofMinutes(3));

    private TestOracle() {
    }

    /** Returns the running container. Its default user's schema belongs to the application under test. */
    public static OracleContainer started() {
        CONTAINER.start(); // Does nothing if already started
        return CONTAINER;
    }

    /** Creates a user with the same privileges as the image's application user, and returns a connection to its schema. */
    public static DriverManagerDataSource createEmptySchema(String name) {
        var oracle = started();
        var admin = JdbcClient.create(new DriverManagerDataSource(
                oracle.getJdbcUrl(), "system", oracle.getPassword()));
        admin.sql("CREATE USER " + name + " IDENTIFIED BY \"" + oracle.getPassword()
                + "\" DEFAULT TABLESPACE users QUOTA UNLIMITED ON users").update();
        admin.sql("GRANT DB_DEVELOPER_ROLE TO " + name).update();
        return new DriverManagerDataSource(oracle.getJdbcUrl(), name, oracle.getPassword());
    }
}
