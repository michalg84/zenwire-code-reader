package com.galka.repo;

public enum Type {
    WORKER("Pracownik"), TASK("Zadanie");


    private final String value;

    Type(final String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
