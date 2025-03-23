package com.galka.service;

import com.galka.dto.HidScanEvent;
import com.galka.exception.WorkerNotFoundException;
import com.galka.repo.EventEntity;
import com.galka.repo.EventParser;
import com.galka.repo.EventRepo;
import com.google.gson.Gson;
import jakarta.annotation.Nonnull;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Objects;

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
        final EventEntity eventEntity;
        try {
            eventEntity = eventParser.toEntity(event);
        } catch (WorkerNotFoundException e) {
            throw new RuntimeException(e);
            //too add message service on new topic
        }
        eventRepo.save(eventEntity);
        messagingTemplate.convertAndSend("/topic/updates", GSON.toJson(event));
    }

    @Override
    public boolean supportsAsyncExecution() {
        return ApplicationListener.super.supportsAsyncExecution();
    }
}
