package com.galka.hid;


import com.galka.dto.HidScanEvent;
import com.galka.service.GsonProvider;
import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;
import com.google.gson.Gson;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static org.apache.commons.lang.StringUtils.contains;

@Slf4j
@Service
@EnableAsync
public class HID implements NativeKeyListener, CommandLineRunner {
    private final EventPublisher eventPublisher;
    private static final Gson GSON = GsonProvider.getInstance();
    private final String prefix;
    private final String separator;
    private final TraceLogger traceLogger = new TraceLogger();
    @Getter
    @Setter
    private boolean scanningActive;

    private Mapped mapped = Mapped.getInstance();

    public HID(@Value("${hid.scan.enabled:true}") boolean scanningActive,
               @Autowired final EventPublisher eventPublisher,
               @Value("${hid.scan.prefix:noprefix}") String prefix,
               @Value("${hid.scan.separator:#}") String separator) {
        this.scanningActive = scanningActive;
        this.eventPublisher = eventPublisher;
        this.prefix = prefix;
        this.separator = separator;
    }

    @Override
    public void run(String... args) {
        startListening(args);
    }

    public void startListening(String[] args) {
        try {
            GlobalScreen.registerNativeHook();
            GlobalScreen.addNativeKeyListener(this);
        } catch (Exception e) {
            log.error("Błąd rejestracji GlobalScreen: {}", e);

        }
    }

    @Override
    public void nativeKeyPressed(NativeKeyEvent nativeEvent) {
        log.trace("nativeKeyPressed: {}", GSON.toJson(nativeEvent));

        if (scanningActive) {
            mapNativeKeyEvent(nativeEvent);
        }

    }


    public Mapped mapNativeKeyEvent(final NativeKeyEvent nativeEvent) {

        if (traceLogger.isTraceEnabled()) {
            traceLogger.traceOnDev(new TraceEvent(nativeEvent, "n/a"));
        }
        Mapped result = Mapped.getInstance();
        log.debug("Mapping: {}", mapped);
        mapped.map(nativeEvent);
        if (this.mapped.isEnter()) {

            result = Mapped.copy(mapped);
            this.mapped = Mapped.getInstance();
            if (contains(result.getResult(), prefix) && contains(result.getResult(), separator)) {
                log.debug("Scanning result is: {}", mapped.getResult());
                final HidScanEvent hidScanEvent = new HidScanEvent(this, result.getResult(), LocalDateTime.now());
                eventPublisher.publishEvent(hidScanEvent);
            }
        }
        return result;
    }

    @Override
    public void nativeKeyReleased(NativeKeyEvent e) {
        log.trace("nativeKeyReleased: {}", GSON.toJson(e));
    }

    @Override
    public void nativeKeyTyped(NativeKeyEvent e) {
        log.trace("nativeKeyTyped: {}", GSON.toJson(e));
    }

    public boolean toggleScanningActive() {
        this.scanningActive = !scanningActive;
        return scanningActive;
    }

}
