package com.galka.api;

import com.galka.dto.*;
import com.galka.exception.WorkerNotFoundException;
import com.galka.hid.EventPublisher;
import com.galka.hid.HID;
import com.galka.service.MessagesService;
import com.galka.service.ReportService;
import com.galka.service.StatMode;
import com.galka.service.StatisticsService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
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
    private final ReportService reportService;
    private final MessagesService messagesService;

    @GetMapping("/backend/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok("UP");
    }

    @GetMapping("/scanning/toggle")
    public ResponseEntity<?> toggleScanning() {
        log.info("API invocation '/scanning/toggle'");
        try {
            final boolean scanningActive = hid.toggleScanningActive();
            log.info("Scanning is active | {}", scanningActive);
            return ResponseEntity.ok(scanningActive);
        } catch (Exception e) {
            log.error("/scanning/toggle || Failed to turn on/off HID scanning");
            return ResponseEntity.internalServerError().body(e.getMessage());
        }

    }

    @GetMapping("/scanning/toggle/status")
    public ResponseEntity<?> getToggleScanning() {
        log.info("API invocation '/scanning/toggle'");
        try {
            final boolean scanningActive = hid.isScanningActive();
            log.info("Get 'scanning active' status | {}", scanningActive);
            return ResponseEntity.ok(scanningActive);
        } catch (Exception e) {
            log.error("/scanning/toggle/get || Failed to turn on/off HID scanning");
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PostMapping("/scanning/manual")
    public ResponseEntity<?> manual(@RequestBody ManualScanDto scan) {
        log.info("API invocation '/scanning/manual' with param || {}: ", scan);
        final String type = scan.type();
        final String value = scan.value();
        if (StringUtils.isEmpty(type) || StringUtils.isEmpty(value)) {
            final String errorMessage = String.format("Pola 'Typ' i 'Zadanie / Imię pracownika' nie mogą być puste | '%s' : '%s'", type, value);
            log.warn(errorMessage);
            return ResponseEntity.badRequest().body(errorMessage);
        }
        final ManualScanEvent event = ManualScanEvent.builder()
                .source(this)
                .type(type)
                .value(value)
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
            statistics = statisticsService.getStatistics(LocalDate.now(), StatMode.CURRENT);
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            log.error("/scanning/statistics || Finished with error {}", e);
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PostMapping("/scanning/report")
    public ResponseEntity<?> getReport(@RequestBody ReportRequestDto request) {
        log.debug("API invocation '/scanning/report'");
        try {
            final String report = reportService.getReport(request.start(), request.end());
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            log.error("/scanning/report || Finished with error {}", e);
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }


    @GetMapping("/scanning/logs")
    public ResponseEntity<?> getMessages() {
        log.info("API invocation '/scanning/logs'");
        final List<ScanEventsDto> statistics;
        try {
            statistics = messagesService.getMessages();
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            log.error("/scanning/logs || Finished with error {}", e);
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }
}

