package com.galka.deprecated;

import org.hid4java.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

@Deprecated
public class HID4JAVA {
    public static void main(String[] args) throws HidException {
        final HID4JAVA hid4JAVA = new HID4JAVA();

        final HidServicesSpecification spec = new HidServicesSpecification();
        spec.setAutoStart(false);
        spec.setScanMode(ScanMode.SCAN_AT_FIXED_INTERVAL_WITH_PAUSE_AFTER_WRITE);
        spec.setPauseInterval(500);
        spec.setAutoShutdown(false);

        HidServices services = HidManager.getHidServices(spec);
        final HidServicesListener listener = new MyHidServicesListener();
        services.addHidServicesListener(listener);
        services.start();


        HidDevice device = getHidDevice(services);

        if (device != null) {
            System.out.println(device.toString());
            hid4JAVA.readData(device);
        } else {
            System.out.println("Nie znaleziono urządzenia");
        }


    }

    private void readData(HidDevice device) {
        if (!device.isClosed() || device.open()) {
            System.out.println("📡 Odbieranie danych...");
            while (true) {
                byte[] buffer = new byte[64]; // Standardowy rozmiar bufora HID
               byte[] bytesRead = device.readAll(500);
                if (bytesRead.length > 0) {
                    String scannedData = new String(buffer, StandardCharsets.UTF_8).trim();
                    System.out.println("Odebrano kod: " + scannedData);
                }
            }
        } else {
            System.out.println("Nie można otworzyć urządzenia HID");
        }
    }

    private static HidDevice getHidDevice(final HidServices services) {
        List<HidDevice> devices = services.getAttachedHidDevices();
        for (HidDevice device : services.getAttachedHidDevices()) {
            System.out.println("Wykryto urządzenie: " + device);
            System.out.println("VID: " + device.getVendorId() + ", PID: " + device.getProductId());
            System.out.println("Otwieranie urządzenia...");

            if (device.open()) {
                System.out.println("Urządzenie otwarte!");
                System.out.println("Manufacturer: " + device.getManufacturer());
                System.out.println("Product: " + device.getProduct());
                System.out.println("Serial Number: " + device.getSerialNumber());
            } else {
                System.out.println("Nie można otworzyć urządzenia");
            }
        }
        HidDevice device = null;
        final Optional<HidDevice> optionalHidDevice = devices.stream()
                .filter(d -> d.getVendorId() == 42340 && d.getProductId() == 61977)
                .findAny();
        return optionalHidDevice.orElseThrow(() -> new RuntimeException("not found "));
    }
}
