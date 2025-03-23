package com.galka.hid;

import com.galka.service.GsonProvider;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.google.gson.Gson;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.List;

@Getter
@EqualsAndHashCode
public class Event {
    public static final Gson GSON = GsonProvider.getInstance();
    private final NativeKeyEvent event;
    private final List<NativeKeyEvent> additionalEvents;


    public Event(NativeKeyEvent event, List<NativeKeyEvent> additionalEvents) {
        this.event = event;
        this.additionalEvents = additionalEvents;
    }

    @Override
    public String toString() {
        return "Event[" + GSON.toJson(this) + "]";
    }

}