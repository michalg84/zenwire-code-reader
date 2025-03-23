package com.galka.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ScanResponseDto(String scanned, LocalDateTime scanDateTime) {

}
