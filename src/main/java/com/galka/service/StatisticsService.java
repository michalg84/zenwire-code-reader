package com.galka.service;

import com.galka.dto.EventsStatsDto;
import com.galka.dto.TaskDto;
import com.galka.repo.app.AppRepo;
import com.galka.repo.app.ApplicationEntity;
import com.galka.repo.event.EventEntity;
import com.galka.repo.event.EventRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class StatisticsService {
    public static final String END_TAG = "END_TAG";
    private final TimestampProvider timestampProvider;
    private final EventRepo eventRepo;
    private final AppRepo appRepo;
    private final String defaultWorkEndHour;

    public StatisticsService(@Autowired final TimestampProvider timestampProvider,
                             @Autowired final EventRepo eventRepo,
                             @Autowired final AppRepo appRepo,
                             @Value("${report.hour.default.end}") final String defaultWorkEndHour) {
        this.timestampProvider = timestampProvider;
        this.eventRepo = eventRepo;
        this.appRepo = appRepo;
        this.defaultWorkEndHour = defaultWorkEndHour;
    }

    public List<EventsStatsDto> getStatistics(final LocalDate date, final StatMode statMode) {

        final Timestamp start = Timestamp.valueOf(date.atStartOfDay());
        final Timestamp end = Timestamp.valueOf(date.atTime(23, 59, 59));
        final List<EventEntity> todayEvents = eventRepo.findAllByCreateDateOrderByCreateDateAsc(start, end);
        if (todayEvents.isEmpty()) {
            return Collections.emptyList();
        }

        final HashMap<String, List<Stat>> workerEvents = new HashMap<>();
        String activeWorker = null;

        for (final EventEntity event : todayEvents) {
            if (event.isWorker()) {
                //todo same worker skan - add END_TAG
                final String worker = event.getWorker().toUpperCase();
                if (worker.equals(activeWorker)) {
                    final LocalTime localTime = event.getCreateDateLocalTime();
                    workerEvents.get(activeWorker).add(Stat.endTagAt(localTime));
                }
                activeWorker = worker;
                workerEvents.putIfAbsent(activeWorker, new ArrayList<>());
            }
            if (activeWorker == null) {
                return Collections.emptyList();
            }
            if (event.isTask()) {
                workerEvents.get(activeWorker)
                        .add(Stat.of(event));
            }
        }

        if (statMode.equals(StatMode.CURRENT)) {
            setEndTimeAtThisMomentForLastTasks(workerEvents);
        } else if (statMode.equals(StatMode.REPORT)) {
            setEndTimeAtLastHeartbeatOrDefault(workerEvents, date);
        }


        for (final Map.Entry<String, List<Stat>> entry : workerEvents.entrySet()) {
            final LinkedList<Stat> statLinkedList = new LinkedList<>(entry.getValue());
            Iterator<Stat> iterator = statLinkedList.listIterator();
            Stat previous = null;
            while (iterator.hasNext()) {
                final Stat stat = iterator.next();

                if (previous == null || previous.getName().equalsIgnoreCase(END_TAG)) {
                    previous = stat;
                } else {
                    previous.setEndTime(stat.getStartTime());
                    previous = stat;
                }
                if (!iterator.hasNext()) {
                    stat.setEndTime(stat.getStartTime());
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
                final List<Stat> stats = task.getValue();
                final Long minutes = countMinutes(stats);
                taskDtos.add(TaskDto.builder()
                        .name(taskName)
                        .startEndTimes(stats.stream().map(Stat::getPrettyStartEnd).toList())
                        .timeInMinutes(minutes.intValue())
                        .build());
            });
            final int totalMinutes = taskDtos.stream().mapToInt(TaskDto::getTimeInMinutes).sum();
            taskDtos.forEach(taskDto -> taskDto.setPercentageOfTotalWork(calculatePercentage(taskDto, totalMinutes)));
            eventsDtos.add(buildEventsStatsDto(taskDtos, entry.getKey(), totalMinutes));
        }

        //todo end dotyczy teraz nowego pracownika, a powinien starego - do sprawdzenia
        return eventsDtos;
    }

    private static long calculatePercentage(final TaskDto taskDto, final int totalMinutes) {
        return Math.round((taskDto.getTimeInMinutes() * 100.0) / totalMinutes);
    }

    private static Long countMinutes(final List<Stat> value) {
        return value.stream().map(Stat::getMinutes).reduce(0L, Long::sum);
    }

    private static Set<Map.Entry<String, List<Stat>>> withoutEndTag(final Set<Map.Entry<String, List<Stat>>> groupedByTask) {
        return groupedByTask
                .stream()
                .filter(task -> !task.getKey().equals(END_TAG))
                .collect(Collectors.toSet());
    }

    private static Set<Map.Entry<String, List<Stat>>> groupByTask(final Map.Entry<String, List<Stat>> entry) {
        return entry.getValue()
                .stream()
                .collect(Collectors.groupingBy(Stat::getName))
                .entrySet();
    }

    private void setEndTimeAtThisMomentForLastTasks(final HashMap<String, List<Stat>> workerEvents) {
        for (final Map.Entry<String, List<Stat>> entry : workerEvents.entrySet()) {
            entry.getValue().add(Stat.endTagAt(timestampProvider.timeNow()));
        }
    }

    private void setEndTimeAtLastHeartbeatOrDefault(final HashMap<String, List<Stat>> workerEvents, final LocalDate date) {
        for (final Map.Entry<String, List<Stat>> entry : workerEvents.entrySet()) {
            final Stat lastStat = entry.getValue().isEmpty() ?
                    new Stat("no tasks", LocalTime.now(), LocalTime.now()) :
                    entry.getValue().getLast();
            if (lastStatEntryIsNotEndTag(lastStat)) {
                final LocalTime lastEventEntryTime = lastStat.getStartTime();
                final LocalTime latest = getLatestHeartbeatOrDefault(date).toLocalTime();
                entry.getValue().add(Stat.builder()
                        .name(END_TAG)
                        .startTime(latest.isAfter(lastEventEntryTime) ? latest : lastEventEntryTime.plusMinutes(1))
                        .build());
            }
        }
    }

    private static boolean lastStatEntryIsNotEndTag(final Stat lastStat) {
        return !END_TAG.equals(lastStat.getName());
    }

    private LocalDateTime getLatestHeartbeatOrDefault(final LocalDate date) {
        final Optional<LocalDateTime> lastHeartbeat = getLastHeartbeat(date);
        return lastHeartbeat.orElse(parseHour(defaultWorkEndHour, date));
    }

    private LocalDateTime parseHour(final String defaultWorkEndHour, final LocalDate date) {
        return date.atTime(LocalTime.parse(defaultWorkEndHour));
    }

    private Optional<LocalDateTime> getLastHeartbeat(final LocalDate date) {
        final LocalDateTime start = date.atStartOfDay();
        final LocalDateTime end = date.plusDays(1).atStartOfDay();
        final List<ApplicationEntity> heartbeats = appRepo.findAllHeartbeatByCreateDateDesc(start, end);
        if (heartbeats.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(heartbeats.getFirst().getDate().toLocalDateTime());
    }

    private static EventsStatsDto buildEventsStatsDto(final List<TaskDto> taskDtos, final String key, final int totalTime) {
        final List<TaskDto> tasks = getTasks(taskDtos);
        return EventsStatsDto.builder()
                .name(key)
                .totalTimeInMinutes(totalTime)
                .tasks(tasks)
                .build();
    }

    private static List<TaskDto> getTasks(final List<TaskDto> taskDtos) {
        return taskDtos.stream()
                .sorted()
                .collect(Collectors.toList());
    }

    //"19.10.2025 - nie działało i zastąpione zostało przez HeartBeat"
    @Deprecated
    //    @PostConstruct // dodac regularne dodawanie end taga co minute ale nie dla workera z updatem
    public void destroy() {
        final List<EventEntity> workers = eventRepo.findAllByCreateDateWhereTypeIsWorker(timestampProvider.startOfToday(), timestampProvider.endOfToday());
        workers.stream()
                .filter(EventEntity::isWorker)
                .map(EventEntity::getWorker)
                .distinct()
                .map(workerName -> EventEntity.builder()
                        .type("WORKER")
                        .worker(workerName)
                        .createDate(Timestamp.valueOf(LocalDateTime.now()))
                        .task(null)
                        .scannedText("App shutting down - auto END_TAG")
                        .updateDate(null)
                        .minutes(null)
                        .build())
                .forEach(entity -> {
                    log.info("END_TAG for worker {}", entity.getWorker());
                    eventRepo.save(entity);
                });
        log.info("Destroyed, added {} end tags", workers.size());
    }
}

