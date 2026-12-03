package com.careflow.model;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalTime;

public class WorkingHours implements Serializable {
    private static final long serialVersionUID = 1L;

    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;

    public WorkingHours(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public boolean contains(LocalTime time, int durationMinutes) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    public boolean overlaps(WorkingHours other) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
