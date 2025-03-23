package com.galka.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ManualScanDto(String type, String value, LocalDateTime scanDateTime) {

}
