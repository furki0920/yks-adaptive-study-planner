/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : Represents a Pomodoro focus session linked to a StudyBlock (UC-05, BR-07).
 */
package com.adu.yksplanner.model;

import java.time.LocalDate;

public class PomodoroSession {

    private final String sessionId;
    private final LocalDate sessionDate;
    private final int workDuration;
    private final int breakDuration;
    private int elapsedSeconds;
    private boolean isPaused;
    private boolean isCompleted;

    public PomodoroSession(String sessionId, int workDuration, int breakDuration) {
        if (workDuration <= 0) {
            throw new IllegalArgumentException("Work duration must be greater than zero.");
        }
        if (breakDuration < 0) {
            throw new IllegalArgumentException("Break duration cannot be negative.");
        }
        this.sessionId = sessionId;
        this.sessionDate = LocalDate.now();
        this.workDuration = workDuration;
        this.breakDuration = breakDuration;
        this.elapsedSeconds = 0;
        this.isPaused = false;
        this.isCompleted = false;
    }

    public void startTimer() {
        this.elapsedSeconds = 0;
        this.isPaused = false;
        this.isCompleted = false;
    }

    public int pauseTimer() {
        this.isPaused = true;
        return elapsedSeconds;
    }

    public int resumeTimer() {
        this.isPaused = false;
        int totalSeconds = workDuration * 60;
        return Math.max(0, totalSeconds - elapsedSeconds);
    }

    public void completeSession() {
        this.isCompleted = true;
        this.isPaused = false;
        this.elapsedSeconds = workDuration * 60;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public boolean isPaused() {
        return isPaused;
    }

    public String getSessionId() {
        return sessionId;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public int getWorkDuration() {
        return workDuration;
    }

    public int getBreakDuration() {
        return breakDuration;
    }

    public int getElapsedSeconds() {
        return elapsedSeconds;
    }
}
