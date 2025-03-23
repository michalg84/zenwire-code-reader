package com.galka.api;

import com.galka.dto.EventsStatsDto;
import com.galka.dto.ScanEventsDto;
import com.galka.dto.ManualScanDto;
import com.galka.dto.ManualScanEvent;
import com.galka.exception.WorkerNotFoundException;
import com.galka.hid.EventPublisher;
import com.galka.hid.HID;
import com.galka.service.MessagesService;
import com.galka.service.StatisticsService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/")
@AllArgsConstructor
public class BarcodeController {

    private HID hid;
    private final EventPublisher eventPublisher;
    private final StatisticsService statisticsService;
    private final MessagesService messagesService;

    @GetMapping("/scanning/toggle")
    public ResponseEntity<?> toggleScanning() {
        try {
            return ResponseEntity.ok(hid.toggleScanningActive());
        } catch (Exception e) {
            log.info("/scanning/toggle || Failed to turn on/off HID scanning");
            return ResponseEntity.internalServerError().body(e.getMessage());
        }

    }

    @PostMapping("/scanning/manual")
    public ResponseEntity<?> manual(@RequestBody ManualScanDto scan) {
        log.info("API invocation '/scanning/manual' with param || {}: ", scan);
        final ManualScanEvent event = ManualScanEvent.builder()
                .source(this)
                .type(scan.type())
                .value(scan.value())
                .localDateTime(LocalDateTime.now())
                .build();

        try {
            eventPublisher.publishEvent(event);
        } catch (WorkerNotFoundException e) {
            log.warn("Najpierw powinien być zeskanowany pracownik");
            return ResponseEntity.badRequest().body("Najpierw powinien być zeskanowany pracownik");
        } catch (Exception e) {
            log.error("/scanning/manual || Event finished with exception || {}", e);
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
        return ResponseEntity.ok(event.toDto());

    }

    @GetMapping("/scanning/statistics")
    public ResponseEntity<?> getStatistics() {
        log.debug("API invocation '/scanning/statistics'");
        final List<EventsStatsDto> statistics;
        try {
            statistics = statisticsService.getStatistics();
        } catch (Exception e) {
            log.error("/scanning/statistics || Finished with error {}", e);
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
        return ResponseEntity.ok(statistics);
    }


    @GetMapping("/scanning/logs")
    public ResponseEntity<?> getMessages() {
        log.debug("API invocation '/scanning/logs'");
        final List<ScanEventsDto> statistics;
        try {
            statistics = messagesService.getMessages();
        } catch (Exception e) {
            log.error("/scanning/logs || Finished with error {}", e);
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
        return ResponseEntity.ok(statistics);
    }

}

