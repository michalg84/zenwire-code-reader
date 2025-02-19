package com.galka;


import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@EnableAsync
public class HID implements NativeKeyListener, CommandLineRunner {
    public static final Gson GSON = GsonProvider.getInstance();
    public static final String PREFIX = "#$#$";

    private Mapped mapped = Mapped.getInstance();

    @Override
    public void run(String... args) {
        startListening(args);
    }

    public void startListening(String[] args) {
        try {
//            logger.setLevel(Level.OFF); // Wyłącz logi JNativeHook
            GlobalScreen.registerNativeHook();
            GlobalScreen.addNativeKeyListener(this);
        } catch (Exception e) {
            log.error("Błąd rejestracji GlobalScreen: {}", e);

        }
    }

    @Override
    public void nativeKeyPressed(NativeKeyEvent nativeEvent) {
        log.trace("nativeKeyPressed: {}", GSON.toJson(nativeEvent));
        mapNativeKeyEvent(nativeEvent);
    }


    Mapped mapNativeKeyEvent(final NativeKeyEvent nativeEvent) {
        Mapped result = Mapped.getInstance();
        log.info("Mapping: {}", mapped);
        mapped.map(nativeEvent);
        if (this.mapped.isEnter()) {
            log.info("Scanning result is: {}", mapped.getResult());

            result = Mapped.copy(mapped);
            this.mapped = Mapped.getInstance();
            if (result.startsWith(PREFIX)) {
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

}
