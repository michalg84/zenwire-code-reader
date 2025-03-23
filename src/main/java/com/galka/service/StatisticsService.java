package com.galka.service;

import com.galka.dto.EventsStatsDto;
import com.galka.dto.TaskDto;
import com.galka.repo.EventEntity;
import com.galka.repo.EventRepo;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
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
                final String lowerCase = event.getWorker().toLowerCase();
//                if (lowerCase.equals(activeWorker)) {
//                    workerEvents.get(activeWorker).add(Stat.builder().name("END_TAG").startTime(event.getCreateDate().toLocalDateTime().toLocalTime()).build());
//                }
                activeWorker = lowerCase;
                workerEvents.putIfAbsent(activeWorker, new ArrayList<>());
            }
            if (event.isTask()) {
                workerEvents.get(activeWorker).add(Stat.builder().name(event.getTask()).startTime(event.getCreateDate().toLocalDateTime().toLocalTime()).build());
            }
        }
        //add END_TAG tocount time till now
        for (final Map.Entry<String, List<Stat>> entry : workerEvents.entrySet()) {
            entry.getValue().add(Stat.builder().name("END_TAG").startTime(LocalTime.now()).build());
        }


        for (final Map.Entry<String, List<Stat>> entry : workerEvents.entrySet()) {
            LocalTime startTimeX = null;
            final LinkedList<Stat> statLinkedList = new LinkedList<>(entry.getValue());
            Iterator<Stat> iterator = statLinkedList.listIterator();
            Stat previous = null;
            while (iterator.hasNext()) {
                final Stat stat = iterator.next();
                final LocalTime startTime1 = stat.startTime;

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

            final Map<String, List<Stat>> collect1 = entry.getValue().stream().collect(Collectors.groupingBy(s -> s.name));
            final Set<Map.Entry<String, List<Stat>>> endTag = collect1.entrySet().stream()
                    .filter(task -> !task.getKey().equals("END_TAG"))
                    .collect(Collectors.toSet());
            endTag.forEach(task -> {
                final String taskName = task.getKey();
                final List<Stat> value = task.getValue();
                final Long minutes = value.stream().map(t -> t.get()).reduce(0L, (a, b) -> a + b);
                taskDtos.add(TaskDto.builder().name(taskName).timeMinutes(minutes.intValue()).build());
            });
            eventsDtos.add(EventsStatsDto.builder().name(entry.getKey()).tasks(taskDtos.stream()
                    .sorted()
                    .collect(Collectors.toList())).build());
        }

        //todo end dotyczy teraz nowego pracownika, apowinien
//        stubByJson();
//        return (List<EventsStatsDto>) o;
        return eventsDtos;
    }

    private static Object stubByJson() {
        final Gson gson = new Gson();
        return gson.fromJson("[\n" +
                "  {\n" +
                "    \"name\": \"John Doe\",\n" +
                "    \"totalTimeMinutes\": 7200,\n" +
                "    \"tasks\": [\n" +
                "      {\n" +
                "        \"name\": \"Task 1\",\n" +
                "        \"timeMinutes\": 2400,\n" +
                "        \"percentageOfTotalWork\": 33.33\n" +
                "      },\n" +
                "      {\n" +
                "        \"name\": \"Task 2\",\n" +
                "        \"timeMinutes\": 2400,\n" +
                "        \"percentageOfTotalWork\": 33.33\n" +
                "      },\n" +
                "      {\n" +
                "        \"name\": \"Task 3\",\n" +
                "        \"timeMinutes\": 2400,\n" +
                "        \"percentageOfTotalWork\": 33.33\n" +
                "      }\n" +
                "    ]\n" +
                "  },\n" +
                "  {\n" +
                "    \"name\": \"Jane Smith\",\n" +
                "    \"totalTimeMinutes\": 5700,\n" +
                "    \"tasks\": [\n" +
                "      {\n" +
                "        \"name\": \"Task A\",\n" +
                "        \"timeMinutes\": 2850,\n" +
                "        \"percentageOfTotalWork\": 50.00\n" +
                "      },\n" +
                "      {\n" +
                "        \"name\": \"Task B\",\n" +
                "        \"timeMinutes\": 2850,\n" +
                "        \"percentageOfTotalWork\": 50.00\n" +
                "      }\n" +
                "    ]\n" +
                "  },\n" +
                "  {\n" +
                "    \"name\": \"Alice Johnson\",\n" +
                "    \"totalTimeMinutes\": 9000,\n" +
                "    \"tasks\": [\n" +
                "      {\n" +
                "        \"name\": \"Task X\",\n" +
                "        \"timeMinutes\": 3000,\n" +
                "        \"percentageOfTotalWork\": 33.33\n" +
                "      },\n" +
                "      {\n" +
                "        \"name\": \"Task Y\",\n" +
                "        \"timeMinutes\": 3000,\n" +
                "        \"percentageOfTotalWork\": 33.33\n" +
                "      },\n" +
                "      {\n" +
                "        \"name\": \"Task Z\",\n" +
                "        \"timeMinutes\": 3000,\n" +
                "        \"percentageOfTotalWork\": 33.33\n" +
                "      }\n" +
                "    ]\n" +
                "  }\n" +
                "]", TypeToken.getParameterized(List.class, EventsStatsDto.class));
    }
}

@Builder
@Setter
@Getter
class Stat {
    String name;
    LocalTime startTime;
    LocalTime endTime;

    long get() {
        return startTime.until(endTime, ChronoUnit.MINUTES);
    }
}
