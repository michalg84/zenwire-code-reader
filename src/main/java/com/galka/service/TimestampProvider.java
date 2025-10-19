package com.galka.service;

import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;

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

    public LocalTime timeNow() {
        return LocalTime.now();
    }
}
