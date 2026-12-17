package com.careflow.pattern.observer;

import java.time.LocalDateTime;

public class HospitalEvent {
    private final EventType eventType;
    private final String message;
    private final Object payload;
    private final LocalDateTime timestamp;

    public HospitalEvent(EventType eventType, String message, Object payload) {
        this.eventType = eventType;
        this.message = message;
        this.payload = payload;
        this.timestamp = LocalDateTime.now();
    }

    public EventType getEventType() {
        return eventType;
    }

    public String getMessage() {
        return message;
    }

    public Object getPayload() {
        return payload;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

}
