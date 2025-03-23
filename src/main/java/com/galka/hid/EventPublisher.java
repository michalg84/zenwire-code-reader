package com.galka.hid;

import com.galka.dto.ScanEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EventPublisher  {

    public ApplicationEventPublisher applicationEventPublisher;

    public EventPublisher(final ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public void publishEvent(final ScanEvent scannedEvent) {
        if (scannedEvent == null || !scannedEvent.valid()) {
            log.error("Event is not valid || {}", scannedEvent);
        }
        applicationEventPublisher.publishEvent(scannedEvent);
    }
}
