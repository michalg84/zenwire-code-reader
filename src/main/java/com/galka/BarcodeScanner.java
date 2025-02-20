package com.galka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BarcodeScanner {
    public static void main(String[] args) {
        System.setProperty("jnativehook.lib.path", "./native");
        SpringApplication.run(BarcodeScanner.class, args);
    }

}
