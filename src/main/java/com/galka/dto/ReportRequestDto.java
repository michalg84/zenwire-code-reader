package com.galka.dto;

import java.time.LocalDateTime;

public record ReportRequestDto(LocalDateTime start, LocalDateTime end) {
}
