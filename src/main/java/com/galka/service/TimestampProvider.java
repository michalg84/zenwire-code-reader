package com.galka.service;

import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.LocalDate;

@Component
public class TimestampProvider {

    public Timestamp startOfToday() {
        final LocalDate today = LocalDate.now();
        return Timestamp.valueOf(today.atStartOfDay());
    }

    public Timestamp endOfToday() {
        final LocalDate today = LocalDate.now();
        return Timestamp.valueOf(today.atTime(23, 59, 59));
    }
}
