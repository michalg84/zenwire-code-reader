package com.galka.service;

import com.galka.dto.HidScanEvent;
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
public class ScannedListener implements ApplicationListener<HidScanEvent> {

    private static final Gson GSON = GsonProvider.getInstance();
    private final SimpMessagingTemplate messagingTemplate;
    private final EventRepo eventRepo;
    private final EventParser eventParser;

    @Transactional
    @Override
    public void onApplicationEvent(@Nonnull final HidScanEvent event) {
        Objects.requireNonNull(event);
        log.info("HID scan event | {}", event);
        final EventEntity eventEntity;
        try {
            eventEntity = eventParser.toEntity(event);
            eventRepo.save(eventEntity);
            messagingTemplate.convertAndSend("/topic/scans", GSON.toJson(event));
        } catch (WorkerNotFoundException e) {
            log.warn("Najpierw powinien być zeskanowany pracownik");
//  todo wysyłanie webSocketem błędów w przypadku skanowania skanerem najpierw zadania.
//   Nie jest tu wywołwywany REST wiec nie można wysłać odpowiedzi restem
//            return ResponseEntity.badRequest().body("Najpierw powinien być zeskanowany pracownik");
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

    @Override
    public boolean supportsAsyncExecution() {
        return ApplicationListener.super.supportsAsyncExecution();
    }
}

