package com.galka.api;


import com.galka.dto.HidScanEvent;
import com.galka.hid.EventPublisher;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@Slf4j
@RestController
@AllArgsConstructor
public class MessageController {

    private final EventPublisher eventPublisher;

    @GetMapping("/test")
    public ResponseEntity<?> test(@RequestParam(name = "scanned") String scanned) {
        log.debug("Received scanned text || {}: ", scanned);
        if (!StringUtils.hasText(scanned)) {
            return ResponseEntity.noContent().build();
        }
        final HidScanEvent event = HidScanEvent.builder()
                .source(this)
                .scannedText(scanned)
                .localDateTime(LocalDateTime.now())
                .build();
        try {
            eventPublisher.publishEvent(event);
        } catch (Exception e) {
            log.error("Event finished with exception || {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
        return ResponseEntity.ok(event);
    }
}
