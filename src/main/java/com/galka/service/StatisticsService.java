package com.galka.service;

import com.galka.dto.EventsStatsDto;
import com.galka.dto.TaskDto;
import com.galka.repo.event.EventEntity;
import com.galka.repo.event.EventRepo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class StatisticsService {
    private TimestampProvider timestampProvider;
    private EventRepo eventRepo;

    public List<EventsStatsDto> getStatistics(final LocalDate date) {

        final Timestamp start = Timestamp.valueOf(date.atStartOfDay());
        Timestamp end = Timestamp.valueOf(date.atTime(23, 59, 59));
        final List<EventEntity> todayEvents = eventRepo.findAllByCreateDateOrderByCreateDateAsc(start, end);
        if (todayEvents.isEmpty()) {
            return List.of();
        }
        final HashMap<String, List<Stat>> workerEvents = new HashMap<>();

        String activeWorker = null;
        for (final EventEntity event : todayEvents) {
            if (event.isWorker()) {
                //todo same worker skan - add END_TAG
                final String worker = event.getWorker().toUpperCase();
                if (worker.equals(activeWorker)) {
                    workerEvents.get(activeWorker).add(Stat.builder()
                            .name("END_TAG")
                            .startTime(event.getCreateDate().toLocalDateTime().toLocalTime())
                            .build());
                }
                activeWorker = worker;
                workerEvents.putIfAbsent(activeWorker, new ArrayList<>());
            }
            if (activeWorker == null) {
                return List.of();
            }
            if (event.isTask()) {
                workerEvents.get(activeWorker)
                        .add(Stat.builder()
                                .name(event.getTask())
                                .startTime(event.getCreateDate().toLocalDateTime().toLocalTime())
                                .build());
            }
        }
//todo przy braku końcowego skanowania w bazie (not implemented) i generowaniu raportu, ostatnij wpis z bazy danych dostaje czas z dzisiaj, a nie z endDate
        setEndTimeAtThisMomentForLastTasks(workerEvents);

        for (final Map.Entry<String, List<Stat>> entry : workerEvents.entrySet()) {
            final LinkedList<Stat> statLinkedList = new LinkedList<>(entry.getValue());
            Iterator<Stat> iterator = statLinkedList.listIterator();
            Stat previous = null;
            while (iterator.hasNext()) {
                final Stat stat = iterator.next();

                if (previous == null || previous.name.equalsIgnoreCase("END_TAG")) {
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

            final Set<Map.Entry<String, List<Stat>>> groupedByTask = groupByTask(entry);
            final Set<Map.Entry<String, List<Stat>>> withoutEndTag = withoutEndTag(groupedByTask);
            withoutEndTag.forEach(task -> {
                final String taskName = task.getKey();
                final List<Stat> value = task.getValue();
                final Long minutes = countMinutes(value);
                taskDtos.add(TaskDto.builder()
                        .name(taskName)
                        .timeMinutes(minutes.intValue())
                        .build());
            });
            eventsDtos.add(buildEventsStatsDto(taskDtos, entry.getKey()));
        }

        //todo end dotyczy teraz nowego pracownika, apowinien
        return eventsDtos;
    }

    private static Long countMinutes(final List<Stat> value) {
        return value.stream().map(Stat::getMinutes).reduce(0L, Long::sum);
    }

    private static Set<Map.Entry<String, List<Stat>>> withoutEndTag(final Set<Map.Entry<String, List<Stat>>> groupedByTask) {
        return groupedByTask
                .stream()
                .filter(task -> !task.getKey().equals("END_TAG"))
                .collect(Collectors.toSet());
    }

    private static Set<Map.Entry<String, List<Stat>>> groupByTask(final Map.Entry<String, List<Stat>> entry) {
        return entry.getValue()
                .stream()
                .collect(Collectors.groupingBy(s -> s.name))
                .entrySet();
    }

    private static void setEndTimeAtThisMomentForLastTasks(final HashMap<String, List<Stat>> workerEvents) {
        for (final Map.Entry<String, List<Stat>> entry : workerEvents.entrySet()) {
            entry.getValue().add(Stat.builder()
                    .name("END_TAG")
                    .startTime(LocalTime.now())
                    .build());
        }
    }

    private static EventsStatsDto buildEventsStatsDto(final List<TaskDto> taskDtos, final String key) {
        final List<TaskDto> tasks = getTasks(taskDtos);
        final int totalTime = tasks.stream().mapToInt(TaskDto::getTimeMinutes).sum();
        return EventsStatsDto.builder()
                .name(key)
                .totalTimeMinutes(totalTime)
                .tasks(tasks)
                .build();
    }

    private static List<TaskDto> getTasks(final List<TaskDto> taskDtos) {
        return taskDtos.stream()
                .sorted()
                .collect(Collectors.toList());
    }

    //    @PostConstruct // dodac regularne dodawanie end taga co minute ale nie dla workera z updatem
//    to by przerwało liczenie czasu, ale dla endTaga ?????
    public void destroy() {
        final List<EventEntity> workers = eventRepo.findAllByCreateDateWhereTypeIsWorker(timestampProvider.startOfToday(), timestampProvider.endOfToday());
        workers.stream()
                .filter(EventEntity::isWorker)
                .map(EventEntity::getWorker)
                .distinct()
                .map(workerName -> {
                    return EventEntity.builder()
                            .type("WORKER")
                            .worker(workerName)
                            .createDate(Timestamp.valueOf(LocalDateTime.now()))
                            .task(null)
                            .scannedText("App shutting down - auto END_TAG")
                            .updateDate(null)
                            .minutes(null)
                            .build();
                })
                .forEach(entity -> {
                    log.info("END_TAG for worker {}", entity.getWorker());
                    eventRepo.save(entity);
                });
        log.info("Destroyed, added {} end tags", workers.size());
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
