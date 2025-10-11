package com.galka.service;

import com.galka.dto.ManualScanEvent;
import com.galka.exception.WorkerNotFoundException;
import com.galka.repo.event.EventEntity;
import com.galka.repo.event.EventParser;
import com.galka.repo.event.EventRepo;
import com.google.gson.Gson;
import jakarta.annotation.Nonnull;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service
@AllArgsConstructor
public class ManualScannedListener implements ApplicationListener<ManualScanEvent> {

    private static final Gson GSON = GsonProvider.getInstance();
    private final SimpMessagingTemplate messagingTemplate;
    private final EventRepo eventRepo;
    private final EventParser eventParser;

    @Transactional
    @Override
    public void onApplicationEvent(@Nonnull final ManualScanEvent event) {
        Objects.requireNonNull(event);
        final EventEntity eventEntity;
        try {
            eventEntity = eventParser.toEntity(event);
            //todo zebranie wszystkich eventów z dziś z zbudowanie responsa w całości
        } catch (WorkerNotFoundException e) {
            log.warn("Najpierw zeskanuj pracownika");
            throw e;
        }
        eventRepo.save(eventEntity);
        messagingTemplate.convertAndSend("/topic/scans", GSON.toJson(event));
    }

    @Override
    public boolean supportsAsyncExecution() {
        return ApplicationListener.super.supportsAsyncExecution();
    }
}
