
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
        setDayOfWeek(dayOfWeek);
        setStartTime(startTime);
        setEndTime(endTime);
    }

    protected WorkingHours() {
        // Default constructor for Gson serialization
    }

    public boolean contains(LocalTime time, int durationMinutes) {
        if (time == null || durationMinutes <= 0 || startTime == null || endTime == null) {
            return false;
        }
        LocalTime slotEnd = time.plusMinutes(durationMinutes);
        // Handle midnight wrap-around if duration pushes past 23:59
        if (slotEnd.isBefore(time)) {
            return false;
        }
        return !time.isBefore(startTime) && !slotEnd.isAfter(endTime);
    }

    public boolean overlaps(WorkingHours other) {
        if (other == null || this.dayOfWeek != other.dayOfWeek) {
            return false;
        }
        if (this.startTime == null || this.endTime == null|| other.startTime == null || other.endTime == null) {
            return false;
        }
        return this.startTime.isBefore(other.endTime) && other.startTime.isBefore(this.endTime);
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(DayOfWeek dayOfWeek) {
        if (dayOfWeek == null) {
            throw new IllegalArgumentException("Day of week cannot be null.");
        }
        this.dayOfWeek = dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        if (startTime == null) {
            throw new IllegalArgumentException("Start time cannot be null.");
        }
        if (this.endTime != null && !startTime.isBefore(this.endTime)) {
            throw new IllegalArgumentException("Start time must be before end time.");
        }
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        if (endTime == null) {
            throw new IllegalArgumentException("End time cannot be null.");
        }
        if (this.startTime != null && !this.startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("End time must be after start time.");
        }
        this.endTime = endTime;
    }


}