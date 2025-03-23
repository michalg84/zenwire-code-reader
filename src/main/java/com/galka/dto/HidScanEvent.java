package com.galka.dto;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.springframework.context.ApplicationEvent;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Getter
@ToString(callSuper = false)
@EqualsAndHashCode(callSuper = false)
public class HidScanEvent extends ApplicationEvent implements ScanEvent {
    private final String scannedText;
    private final LocalDateTime scanDateTime;


    public HidScanEvent(final Object source, final String scannedText, final LocalDateTime scanDateTime) {
        super(source);
        this.scannedText = scannedText;
        this.scanDateTime = scanDateTime;
    }

    public ScanResponseDto toDto() {
        return ScanResponseDto.builder().scanned(this.scannedText).scanDateTime(this.scanDateTime).build();
    }

    public static ScannedEventBuilder builder() {
        return new ScannedEventBuilder();
    }

    @Override
    public boolean valid() {
        return StringUtils.hasLength(scannedText);
    }

    public static class ScannedEventBuilder {
        private String scannedText;
        private LocalDateTime localDateTime;
        private Object source;

        ScannedEventBuilder() {
        }

        public ScannedEventBuilder scannedText(String scannedText) {
            this.scannedText = scannedText;
            return this;
        }

        public ScannedEventBuilder localDateTime(LocalDateTime localDateTime) {
            this.localDateTime = localDateTime;
            return this;
        }

        public ScannedEventBuilder source(Object source) {
            this.source = source;
            return this;
        }

        public HidScanEvent build() {
            return new HidScanEvent(this.source, this.scannedText, this.localDateTime);
        }

        public String toString() {
            return "ScannedEvent.ScannedEventBuilder(scannedText=" + this.scannedText + ", localDateTime=" + this.localDateTime + ")";
        }
    }
}
