package com.galka.dto;

import lombok.*;

import java.util.List;

@Builder
@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class TaskDto implements Comparable<TaskDto> {
    private String name;
    private int timeInMinutes;
    private List<String> startEndTimes;
    @Setter
    private double percentageOfTotalWork;

    @Override
    public int compareTo(final TaskDto o) {
        return this.name.compareTo(o.name);
    }
}
