package com.careflow.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.careflow.pattern.observer.EventType;

public class ActivityLogEntry implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String entryId;
    private final EventType eventType;
    private final String description;
    private final LocalDateTime timestamp;

    public ActivityLogEntry(String entryId, EventType eventType, String description, LocalDateTime timestamp) {
        this.entryId = entryId;
        this.eventType = eventType;
        this.description = description != null ? description : "";
        this.timestamp = timestamp != null ? timestamp : LocalDateTime.now();
    }

    public String getEntryId() {
        return entryId;
    }

    public EventType getEventType() {
        return eventType;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String formatEntry() {
        String ts = timestamp != null ? timestamp.format(TS_FMT) : "N/A";
        String typeName = eventType != null ? eventType.name() : "EVENT";
        return String.format("[%s] [%s] %s", ts, typeName, description);
    }

    @Override
    public String toString() {
        return formatEntry();
    }
}