package com.galka.dto;


import lombok.Value;

@Value
public class ScanEventsDto {
    String scanned;
    String scanDateTime;
    long id;
}
