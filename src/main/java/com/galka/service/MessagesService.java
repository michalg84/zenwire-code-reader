package com.galka.service;

import com.galka.dto.ScanEventsDto;
import com.galka.repo.event.EventEntity;
import com.galka.repo.event.EventRepo;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class MessagesService {

    private EventRepo eventRepo;


    public List<ScanEventsDto> getMessages() {
        final LocalDate today = LocalDate.now();
        final Timestamp start = Timestamp.valueOf(today.atStartOfDay());
        Timestamp end = Timestamp.valueOf(today.atTime(23, 59, 59));
        final List<EventEntity> todayEvents = eventRepo.findAllByCreateDateOrderByCreateDateAsc(start, end);

        return todayEvents.stream()
                .map(event -> new ScanEventsDto(event.getScanLog(),
                        event.getCreateDate().toLocalDateTime().toLocalTime().format(DateTimeFormatter.ISO_TIME),
                        event.getId()))
                .toList()
                .reversed();
    }
}
