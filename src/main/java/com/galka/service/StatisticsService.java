package com.galka.service;

import com.galka.dto.EventsStatsDto;
import com.galka.dto.TaskDto;
import com.galka.repo.EventEntity;
import com.galka.repo.EventRepo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class StatisticsService {

    private EventRepo eventRepo;

    public List<EventsStatsDto> getStatistics() { //todo by date or separate method to get report/export?

        final LocalDate today = LocalDate.now();
        final Timestamp start = Timestamp.valueOf(today.atStartOfDay());
        Timestamp end = Timestamp.valueOf(today.atTime(23, 59, 59));
        final List<EventEntity> todayEvents = eventRepo.findAllByCreateDateOrderByCreateDateAsc(start, end);
        final HashMap<String, List<Stat>> workerEvents = new HashMap<>();

        String activeWorker = null;
        for (final EventEntity event : todayEvents) {
            if (event.isWorker()) {
                //todo same worker skan - add END_TAG
                final String worker = event.getWorker().toUpperCase();
//                if (workerUpper.equals(activeWorker)) {
//                    workerEvents.get(activeWorker).add(Stat.builder().name("END_TAG").startTime(event.getCreateDate().toLocalDateTime().toLocalTime()).build());
//                }
                activeWorker = worker;
                workerEvents.putIfAbsent(activeWorker, new ArrayList<>());
            }
            if (event.isTask()) {
                workerEvents.get(activeWorker).add(Stat.builder().name(event.getTask()).startTime(event.getCreateDate().toLocalDateTime().toLocalTime()).build());
            }
        }
        //add END_TAG to account time till now
        for (final Map.Entry<String, List<Stat>> entry : workerEvents.entrySet()) {
            entry.getValue().add(Stat.builder().name("END_TAG").startTime(LocalTime.now()).build());
        }


        for (final Map.Entry<String, List<Stat>> entry : workerEvents.entrySet()) {
            final LinkedList<Stat> statLinkedList = new LinkedList<>(entry.getValue());
            Iterator<Stat> iterator = statLinkedList.listIterator();
            Stat previous = null;
            while (iterator.hasNext()) {
                final Stat stat = iterator.next();

                if (previous == null /*|| previous.name.equalsIgnoreCase("END_TAG")*/) {
                    previous = stat;
                } else {
                    previous.setEndTime(stat.startTime);
                    previous = stat;
                }
                if (!iterator.hasNext()) {
                    stat.setEndTime(stat.startTime);
                }
            }
        }
        List<EventsStatsDto> eventsDtos = new ArrayList<>();
        for (final Map.Entry<String, List<Stat>> entry : workerEvents.entrySet()) {
            List<TaskDto> taskDtos = new ArrayList<>();

            final Set<Map.Entry<String, List<Stat>>> groupedByTaskName = entry.getValue()
                    .stream()
                    .collect(Collectors.groupingBy(s -> s.name))
                    .entrySet()
                    .stream()
                    .filter(task -> !task.getKey().equals("END_TAG"))
                    .collect(Collectors.toSet());
            groupedByTaskName.forEach(task -> {
                final String taskName = task.getKey();
                final List<Stat> value = task.getValue();
                final Long minutes = value.stream().map(Stat::getMinutes).reduce(0L, Long::sum);
                taskDtos.add(TaskDto.builder().name(taskName).timeMinutes(minutes.intValue()).build());
            });
            eventsDtos.add(getEventsStatsDto(entry, taskDtos));
        }

        //todo end dotyczy teraz nowego pracownika, apowinien
        return eventsDtos;
    }

    private static EventsStatsDto getEventsStatsDto(final Map.Entry<String, List<Stat>> entry, final List<TaskDto> taskDtos) {
        final List<TaskDto> tasks = getTasks(taskDtos);
        final int totalTime = tasks.stream().mapToInt(TaskDto::getTimeMinutes).sum();
        return EventsStatsDto.builder()
                .name(entry.getKey())
                .totalTimeMinutes(totalTime)
                .tasks(tasks)
                .build();
    }

    private static List<TaskDto> getTasks(final List<TaskDto> taskDtos) {
        return taskDtos.stream()
                .sorted()
                .collect(Collectors.toList());
    }
}

@Builder
@Setter
@Getter
class Stat {
    String name;
    LocalTime startTime;
    LocalTime endTime;

    long getMinutes() {
        return startTime.until(endTime, ChronoUnit.MINUTES);
    }
}
