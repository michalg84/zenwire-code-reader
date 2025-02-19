package com.galka;

import com.github.kwhat.jnativehook.NativeHookException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.beans.factory.annotation.Autowired;
import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;

import java.util.logging.Level;
import java.util.logging.Logger;

//@Component
//@EnableAsync
//todokept as a template
public class HidListener implements NativeKeyListener, CommandLineRunner {

    private final StringBuilder barcodeBuffer = new StringBuilder();
    private boolean shiftPressed = false;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${frontend.url}")  // Pobiera URL frontendu z application.properties
    private String frontendUrl;

    @Override
    public void run(String... args) {
        startListening();
    }

    @Async
    public void startListening() {
        try {
            Logger logger = Logger.getLogger(GlobalScreen.class.getPackage().getName());
            logger.setLevel(Level.OFF);
            GlobalScreen.registerNativeHook();
            GlobalScreen.addNativeKeyListener(this);
        } catch (NativeHookException e) {
            throw new RuntimeException("Błąd rejestracji GlobalScreen", e);
        }
    }

    @Override
    public void nativeKeyPressed(NativeKeyEvent e) {
//        int keyCode = e.getKeyCode();
//
//        if (keyCode == NativeKeyEvent.VC_LEFT_SHIFT || keyCode == NativeKeyEvent.VC_RIGHT_SHIFT) {
//            shiftPressed = true;
//        } else {
//            char keyChar = shiftPressed ? KeyMapper.getShiftedKeyName(keyCode) : KeyMapper.getKeyName(keyCode);
//
//            if (keyChar != '\0') {
//                barcodeBuffer.append(keyChar);
//            }
//
//            if (keyCode == NativeKeyEvent.VC_ENTER) { // Koniec kodu
//                String scannedCode = barcodeBuffer.toString();
//                barcodeBuffer.setLength(0);
//
//                if (scannedCode.startsWith("PREFIX")) { // Sprawdzenie, czy to kod z czytnika
//                    sendToFrontend(scannedCode);
//                }
//            }
//        }
    }

    @Override
    public void nativeKeyReleased(NativeKeyEvent e) {
//        if (e.getKeyCode() == NativeKeyEvent.VC_LEFT_SHIFT || e.getKeyCode() == NativeKeyEvent.VC_RIGHT_SHIFT) {
//            shiftPressed = false;
//        }
    }

    @Override
    public void nativeKeyTyped(NativeKeyEvent e) {
        // Nie jest potrzebne w tym przypadku
    }

    private void sendToFrontend(String scannedCode) {
        String url = frontendUrl + "/barcode?code=" + scannedCode;
        restTemplate.getForObject(url, String.class);
        System.out.println("📤 Wysłano kod do frontendu: " + scannedCode);
    }
}
