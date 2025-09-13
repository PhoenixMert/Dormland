// src/main/java/com/dormland/model/TimeSlot.java
package com.dormland.model;

import java.time.LocalDateTime;

public class TimeSlot {

    private LocalDateTime startTime, endTime;

    public TimeSlot(LocalDateTime start, LocalDateTime end) {
        this.startTime = start;
        this.endTime = end;
    }

    public boolean isOverlapping(TimeSlot other) {
        return startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
    }

    // getters...
}
