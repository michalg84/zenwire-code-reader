package com.galka.repo.event;

public record Scanned(Type type, String task, String worker) {
    boolean isTask() {
        return Type.TASK.equals(type);
    }

    boolean isWorker() {
        return Type.WORKER.equals(type);
    }
}
