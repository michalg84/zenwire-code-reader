package com.galka.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
public class ApplicationStatusScheduler {

    private final JdbcTemplate jdbc;

    public ApplicationStatusScheduler(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // every 5 minutes at second 0
    @Scheduled(cron = "0 */5 * * * *")
    @Transactional
    public void insertStatusHeartbeat() {
        try {
            jdbc.update(
                    "UPDATE application SET date = CURRENT_TIMESTAMP " +
                            "WHERE id = (SELECT id FROM application WHERE event = ? ORDER BY date DESC LIMIT 1)",
                    "heartbeat"
            );
        } catch (Exception e) {
            log.error("Failed to update heartbeat", e);
        }
    }
}
