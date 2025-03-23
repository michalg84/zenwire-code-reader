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
public class ManualScanEvent extends ApplicationEvent implements ScanEvent {
    private final String type;
    private final String value;
    private final LocalDateTime scanDateTime;


    public ManualScanEvent(final Object source, final String type, final String value, final LocalDateTime scanDateTime) {
        super(source);
        this.type = type;
        this.value = value;
        this.scanDateTime = scanDateTime;
    }

    public static ManualEventBuilder builder() {
        return new ManualEventBuilder();
    }


    @Override
    public boolean valid() {
        return StringUtils.hasLength(type);
    }

    public ScanResponseDto toDto() {
        return ScanResponseDto.builder().scanned(this.type +" : " + this.value).scanDateTime(this.scanDateTime).build();
    }

    public static class ManualEventBuilder {
        private String type;
        private String value;
        private LocalDateTime localDateTime;
        private Object source;

        ManualEventBuilder() {
        }

        public ManualEventBuilder type(String type) {
            this.type = type;
            return this;
        }

        public ManualEventBuilder value(String value) {
            this.value = value;
            return this;
        }

        public ManualEventBuilder localDateTime(LocalDateTime localDateTime) {
            this.localDateTime = localDateTime;
            return this;
        }

        public ManualEventBuilder source(Object source) {
            this.source = source;
            return this;
        }

        public ManualScanEvent build() {
            return new ManualScanEvent(this.source, this.type, this.value, this.localDateTime);
        }

        public String toString() {
            return "ManualEvent.ManualEventBuilder(type=" + this.type + ", value=" + this.value + ", localDateTime=" + this.localDateTime + ")";
        }
    }
}
