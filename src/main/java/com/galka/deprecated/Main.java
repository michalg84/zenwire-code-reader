package com.galka.deprecated;

import com.fazecast.jSerialComm.SerialPort;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) {


        // List all available serial ports
        SerialPort[] ports = SerialPort.getCommPorts();
        if (ports.length == 0) {
            System.out.println("No serial ports found. Is your scanner connected?");
            return;
        }

        // Auto-detect scanner (you can specify COM port manually if needed)
        SerialPort scannerPort = null;
        for (SerialPort port : ports) {
            System.out.println("Found port: " + port.getSystemPortName());
            if (port.getDescriptivePortName().toLowerCase().contains("bluetooth") ||
                    port.getDescriptivePortName().toLowerCase().contains("serial")) {
                scannerPort = port;
                break;
            }
            if (port.getSerialNumber().equals("COM3")) {
                scannerPort = port;
            }
        }

        if (scannerPort == null) {
            System.out.println("No suitable scanner detected. Try specifying the port manually.");
            return;
        }

        // Open serial port
        scannerPort.setBaudRate(9600); // Most barcode scanners use 9600 or 115200
        scannerPort.setComPortTimeouts(SerialPort.TIMEOUT_READ_BLOCKING, 0, 0);
        if (!scannerPort.openPort()) {
            System.out.println("Failed to open the serial port.");
            return;
        }

        System.out.println("Connected to " + scannerPort.getSystemPortName() + ". Waiting for QR codes...");

        try (InputStream inputStream = scannerPort.getInputStream()) {
            byte[] buffer = new byte[1024];
            int bytesRead;

            while (true) { // Continuous reading
                bytesRead = inputStream.read(buffer);
                if (bytesRead > 0) {
                    String scannedData = new String(buffer, 0, bytesRead, StandardCharsets.UTF_8).trim();
                    System.out.println("Scanned QR Code: " + scannedData);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            scannerPort.closePort();
        }
    }
}
