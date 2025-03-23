package com.galka.dto;


import lombok.Value;

@Value
public class ScanEventsDto {
    private String scanned;
    private String scanDateTime;
    private long id;
}
