package com.galka;

import com.galka.service.GsonProvider;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.google.gson.Gson;

import java.util.Objects;

class TestEvent {
    public static final Gson GSON = GsonProvider.getInstance();
    private final NativeKeyEvent in;
    private final String out;

    public TestEvent(final NativeKeyEvent in, final String out) {
        this.in = in;
        this.out = out;
    }

    public NativeKeyEvent getIn() {
        return in;
    }

    public String getOut() {
        return out;
    }

    @Override
    public boolean equals(final Object o) {
        if (!(o instanceof final TestEvent testEvent)) return false;
        return Objects.equals(in, testEvent.in) && Objects.equals(out, testEvent.out);
    }

    @Override
    public int hashCode() {
        return Objects.hash(in, out);
    }

    @Override
    public String toString() {
        return "Event{" +
                "in=" + GSON.toJson(in) +
                ", out='" + out + '\'' +
                '}';
    }
}
