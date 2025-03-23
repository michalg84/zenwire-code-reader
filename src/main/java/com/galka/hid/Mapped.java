package com.galka.hid;

import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.galka.hid.KeyMapper.UNKNOWN;

@Getter
@Slf4j
public class Mapped {
    private String result;
    private Status status;
    private final List<NativeKeyEvent> nativeEvents = new ArrayList<>();

    Mapped(final String result, final Status status, NativeKeyEvent nativeKeyEvent) {
        this.result = Objects.requireNonNull(result);
        this.status = Objects.requireNonNull(status);
        if (nativeKeyEvent != null) {
            this.nativeEvents.add(nativeKeyEvent);
        }
    }

    private Mapped(final Mapped mapped) {
        this.result = Objects.requireNonNull(mapped.result);
        this.status = Objects.requireNonNull(mapped.status);
        this.nativeEvents.addAll(mapped.nativeEvents);

    }

    public static Mapped getInstance() {
        return new Mapped("", Status.IN_PROGRESS, null);
    }

    public static Mapped copy(final Mapped mapped) {
        return new Mapped(mapped);
    }

    public String getResultWithoutPrefix(final String prefix) {
        return result.contains(prefix) && !prefix.isBlank() ?
                result.substring(result.length() - prefix.length() - 1, result.length()) : result;
    }

    public boolean isEnter() {
        return Status.TEXT_MAPPING_FINISHED.equals(status);
    }

    public boolean startsWith(final String prefix) {
        return this.result != null && this.result.startsWith(prefix);
    }

    @Override
    public String toString() {
        return "Mapped{" +
                "result='" + result + '\'' +
                ", status=" + status +
                ", nativeEvents=" + nativeEvents.size() +
                '}';
    }

    public void map(final NativeKeyEvent nativeEvent) {
        if (nativeEvent.getModifiers() != 0 && nativeEvent.getKeyLocation() > 1) {
            nativeEvents.add(nativeEvent);
            status = Status.IN_PROGRESS;
            return;
        }
        final Event event = new Event(nativeEvent, nativeEvents);
        final String mapped = KeyMapper.map(event);
        log.debug("Mapped event: {}", mapped);
        nativeEvents.clear();
        if ("Enter".equalsIgnoreCase(mapped)) {
            status = Status.TEXT_MAPPING_FINISHED;
            return;
        }
        if (UNKNOWN.equalsIgnoreCase(mapped)) {
            log.error("UNKNOWN: {}", event);
        }
        status = Status.CHAR_MAPPED;
        result += mapped;
    }
}
