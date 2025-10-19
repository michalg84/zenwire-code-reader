package com.galka.repo.event;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.time.LocalTime;

@Entity
@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "EVENTS")
public class EventEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "SCANNED")
    private String scannedText;
    @Column(name = "TASK")
    private String task;
    @Column(name = "TYPE")
    private String type;
    @Column(name = "WORKER")
    private String worker;
    @Column(name = "CREATE_DATE")
    private Timestamp createDate;
    @Column(name = "UPDATE_DATE")
    private Timestamp updateDate;
    @Column(name = "MINUTES")
    private Integer minutes;

    public boolean isWorker() {
        return type.equals(Type.WORKER.name());
    }

    public boolean isTask() {
        return type.equals(Type.TASK.name());
    }

    public String getScanLog() {
        return Type.valueOf(type).getValue() + " : " + worker +  (task == null ? "" : " : " + task);
    }

    public LocalTime getCreateDateLocalTime() {
        return this.createDate.toLocalDateTime().toLocalTime();
    }
}
