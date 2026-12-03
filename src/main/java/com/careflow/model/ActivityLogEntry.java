package com.careflow.model;

import com.careflow.pattern.observer.EventType;
import java.io.Serializable;
import java.time.LocalDateTime;

public class ActivityLogEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    private String entryId;
    private EventType eventType;
    private String description;
    private LocalDateTime timestamp;

    public ActivityLogEntry(String entryId, EventType eventType, String description, LocalDateTime timestamp) {
        this.entryId = entryId;
        this.eventType = eventType;
        this.description = description;
        this.timestamp = timestamp;
    }

    public String getEntryId() {
        return entryId;
    }

    public String formatEntry() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
