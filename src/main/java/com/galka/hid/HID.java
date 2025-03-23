package com.galka.hid;


import com.galka.dto.HidScanEvent;
import com.galka.service.GsonProvider;
import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@EnableAsync
public class HID implements NativeKeyListener, CommandLineRunner {
    public boolean scanningActive = false;
    private final EventPublisher eventPublisher;
    public static final Gson GSON = GsonProvider.getInstance();
    public final String prefix;

    private Mapped mapped = Mapped.getInstance();

    public HID(@Autowired final EventPublisher eventPublisher, @Value("${app.prefix:noprefix}") String prefix) {
        this.eventPublisher = eventPublisher;
        this.prefix = prefix;
    }

    @Override
    public void run(String... args) {
        startListening(args);
    }

    public void startListening(String[] args) {
        try {
//            logger.setLevel(Level.OFF); // Wyłącz logi JNativeHook
//            GlobalScreen.registerNativeHook();
//            GlobalScreen.addNativeKeyListener(this);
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
        Mapped result = Mapped.getInstance();
        log.info("Mapping: {}", mapped);
        mapped.map(nativeEvent);
        if (this.mapped.isEnter()) {
            log.info("Scanning result is: {}", mapped.getResult());

            result = Mapped.copy(mapped);
            this.mapped = Mapped.getInstance();
            if (result.startsWith(prefix)) {
                final HidScanEvent hidScanEvent = new HidScanEvent(this, result.getResult(), LocalDateTime.now());
                eventPublisher.publishEvent(hidScanEvent);
//todo register observer and trigeger web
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
