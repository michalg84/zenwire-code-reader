package com.galka.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Builder
@Value
public class EventsStatsDto {
    String name;
    int totalTimeInMinutes;
    List<TaskDto> tasks;
}