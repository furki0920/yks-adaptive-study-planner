/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : Represents a recurring weekly slot inside a ScheduleTemplate (UC-03).
 */
package com.adu.yksplanner.model;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class TemplateSlot {

    private final DayOfWeek dayOfWeek;
    private final LocalTime startTime;
    private final int durationInMinutes;
    private final Topic topic;

    public TemplateSlot(DayOfWeek dayOfWeek, LocalTime startTime, int durationInMinutes, Topic topic) {
        if (dayOfWeek == null || startTime == null) {
            throw new IllegalArgumentException("Day of week and start time must not be null.");
        }
        if (durationInMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be greater than zero.");
        }
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.durationInMinutes = durationInMinutes;
        this.topic = topic;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public int getDurationInMinutes() {
        return durationInMinutes;
    }

    public Topic getTopic() {
        return topic;
    }
}