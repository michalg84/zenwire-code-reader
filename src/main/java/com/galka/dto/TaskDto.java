package com.galka.dto;

import lombok.Builder;
import lombok.Value;

@Builder
@Value
public class TaskDto implements Comparable<TaskDto> {
    String name;
    int timeMinutes;
    double percentageOfTotalWork;

    @Override
    public int compareTo(final TaskDto o) {
        return this.name.compareTo(o.name);
    }
}
