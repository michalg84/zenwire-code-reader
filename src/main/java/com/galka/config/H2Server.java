package com.galka.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.h2.tools.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.sql.SQLException;

@Component
@DependsOn({"dataSource", "jdbcTemplate", "transactionManager"})
public class H2Server {

    private static final Logger log = LoggerFactory.getLogger(H2Server.class);
    private final TransactionTemplate tx;
    private final JdbcTemplate jdbc;
    private final String[] args;
    private Server server;

    public H2Server(final TransactionTemplate tx, final JdbcTemplate jdbc, final String... args) {
        this.tx = tx;
        this.jdbc = jdbc;
        this.args = args;
    }

    @PostConstruct
    public void start() {
        try {
            server = Server.createTcpServer(args).start();
            log.info("H2 TCP server started on port {}", server.getPort());
            tx.execute(status -> {
                // adjust table/columns to your schema
                jdbc.update("INSERT INTO application (event, date) VALUES ('start', CURRENT_TIMESTAMP);");
                jdbc.update("INSERT INTO application (event, date) VALUES ('heartbeat', CURRENT_TIMESTAMP);");

                return null;
            });
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to start H2 TCP server", e);
        }
    }

    @PreDestroy
    public void shutdown() {
        log.info("Performing custom shutdown steps for H2 server...");
        int updated = -1;
        try {
            updated = jdbc.update("INSERT INTO application (event, date) VALUES ('stop', CURRENT_TIMESTAMP);");

        } catch (Exception e) {
            log.error("Failed to insert stop event during shutdown", e);
        } finally {

            if (server != null && server.isRunning(false)) {
                server.stop();
                log.info("H2 TCP server stopped. Insert successful: {}", updated == 1);
            } else {
                log.info("H2 TCP server not running or already stopped.");
            }
        }
    }
}
