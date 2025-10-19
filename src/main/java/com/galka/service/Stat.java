package com.galka.service;

import com.galka.repo.event.EventEntity;
import lombok.*;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

import static com.galka.service.StatisticsService.END_TAG;

@Builder
@Setter
@Getter
@ToString
@AllArgsConstructor
class Stat {
    public static final DateTimeFormatter PRETTY = DateTimeFormatter.ofPattern("HH:mm:ss");
    private String name;
    private LocalTime startTime;
    private LocalTime endTime;

    long getMinutes() {
        return startTime.until(endTime, ChronoUnit.MINUTES);
    }

    public static Stat of(EventEntity event) {
        return Stat.builder()
                .name(event.getTask())
                .startTime(event.getCreateDateLocalTime())
                .build();
    }

    public static Stat endTagAt(LocalTime time) {
        return Stat.builder()
                .name(END_TAG)
                .startTime(time)
                .build();
    }

    public String getPrettyStartEnd() {
        return startTime == null ? "n/d" : startTime.format(PRETTY) + " - " +
                (endTime == null ? "n/d" : endTime.format(PRETTY));
    }


}
