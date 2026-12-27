/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : Represents a scheduled study block with overlap checks (BR-03), overdue detection (BR-04), and Pomodoro tracking (UC-05).
 */
package com.adu.yksplanner.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StudyBlock {

    private final String blockId;
    private LocalDate scheduledDate;
    private LocalTime startTime;
    private int durationInMinutes;
    private ExecutionStatus executionStatus;
    private final Topic coveredTopic;
    private final List<PomodoroSession> pomodoroSessions;

    public StudyBlock(String blockId, LocalDate scheduledDate, LocalTime startTime, int durationInMinutes, Topic coveredTopic) {
        if (durationInMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be greater than zero.");
        }
        this.blockId = blockId;
        this.scheduledDate = scheduledDate;
        this.startTime = startTime;
        this.durationInMinutes = durationInMinutes;
        this.executionStatus = ExecutionStatus.PLANNED;
        this.coveredTopic = coveredTopic;
        this.pomodoroSessions = new ArrayList<>();
    }

    public boolean overlapsWith(LocalDate date, LocalTime otherStartTime, int otherDuration) {
        if (date == null || otherStartTime == null || otherDuration <= 0) {
            return false;
        }
        LocalDateTime thisStart = LocalDateTime.of(this.scheduledDate, this.startTime);
        LocalDateTime thisEnd = thisStart.plusMinutes(this.durationInMinutes);
        LocalDateTime otherStart = LocalDateTime.of(date, otherStartTime);
        LocalDateTime otherEnd = otherStart.plusMinutes(otherDuration);
        return thisStart.isBefore(otherEnd) && otherStart.isBefore(thisEnd);
    }

    public void markCompleted() {
        this.executionStatus = ExecutionStatus.COMPLETED;
    }

    public boolean checkAndFlagOverdue(LocalDateTime now) {
        if (now == null || this.executionStatus == ExecutionStatus.COMPLETED || this.executionStatus == ExecutionStatus.OVERDUE) {
            return false;
        }
        LocalDateTime blockEnd = LocalDateTime.of(this.scheduledDate, this.startTime).plusMinutes(this.durationInMinutes);
        if (now.isAfter(blockEnd)) {
            this.executionStatus = ExecutionStatus.OVERDUE;
            return true;
        }
        return false;
    }

    public void rescheduleTo(LocalDate newDate, LocalTime newTime) {
        this.scheduledDate = newDate;
        this.startTime = newTime;
        this.executionStatus = ExecutionStatus.RESCHEDULED;
    }

    public PomodoroSession startPomodoro(String sessionId, int workDuration, int breakDuration) {
        PomodoroSession session = new PomodoroSession(sessionId, workDuration, breakDuration);
        session.startTimer();
        this.pomodoroSessions.add(session);
        return session;
    }

    public PomodoroSession findPomodoroById(String sessionId) {
        if (sessionId == null) {
            return null;
        }
        for (PomodoroSession session : pomodoroSessions) {
            if (sessionId.equals(session.getSessionId())) {
                return session;
            }
        }
        return null;
    }

    public String getBlockId() {
        return blockId;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public int getDurationInMinutes() {
        return durationInMinutes;
    }

    public ExecutionStatus getExecutionStatus() {
        return executionStatus;
    }

    public void setExecutionStatus(ExecutionStatus executionStatus) {
        this.executionStatus = executionStatus;
    }

    public Topic getCoveredTopic() {
        return coveredTopic;
    }

    public List<PomodoroSession> getPomodoroSessions() {
        return Collections.unmodifiableList(pomodoroSessions);
    }
}
