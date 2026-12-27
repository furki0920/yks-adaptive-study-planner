/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : TDD unit tests for StudyBlock overlap/overdue rules (BR-03, BR-04) and Pomodoro lifecycle (UC-05).
 */
package com.adu.yksplanner;

import com.adu.yksplanner.model.ExamType;
import com.adu.yksplanner.model.ExecutionStatus;
import com.adu.yksplanner.model.PomodoroSession;
import com.adu.yksplanner.model.StudyBlock;
import com.adu.yksplanner.model.Topic;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class StudyBlockAndPomodoroTest {

    private StudyBlock block;

    @BeforeEach
    void setup() {
        Topic derivatives = new Topic("TOP-101", "Derivatives", "Mathematics", ExamType.AYT);
        block = new StudyBlock("BLK-1", LocalDate.of(2026, 12, 14), LocalTime.of(10, 0), 90, derivatives);
    }

    @Test
    @DisplayName("BR-03: Detects overlapping slots on the same date and allows adjacent slots")
    void shouldDetectOverlappingIntervalsAndAllowAdjacentBlocks() {
        assertTrue(block.overlapsWith(LocalDate.of(2026, 12, 14), LocalTime.of(11, 0), 60));
        assertFalse(block.overlapsWith(LocalDate.of(2026, 12, 14), LocalTime.of(11, 30), 60));
        assertFalse(block.overlapsWith(LocalDate.of(2026, 12, 15), LocalTime.of(10, 30), 60));
    }

    @Test
    @DisplayName("BR-04: Flags PLANNED block as OVERDUE only after its end time passes")
    void shouldFlagPlannedBlockAsOverdueOnlyAfterEndTime() {
        LocalDateTime exactEnd = LocalDateTime.of(2026, 12, 14, 11, 30);
        LocalDateTime oneMinuteLate = LocalDateTime.of(2026, 12, 14, 11, 31);

        assertFalse(block.checkAndFlagOverdue(LocalDateTime.of(2026, 12, 14, 11, 0)));
        assertEquals(ExecutionStatus.PLANNED, block.getExecutionStatus());

        assertFalse(block.checkAndFlagOverdue(exactEnd));
        assertEquals(ExecutionStatus.PLANNED, block.getExecutionStatus());

        assertTrue(block.checkAndFlagOverdue(oneMinuteLate));
        assertEquals(ExecutionStatus.OVERDUE, block.getExecutionStatus());
    }

    @Test
    @DisplayName("BR-04: Does not flag a COMPLETED block as OVERDUE")
    void shouldNotFlagCompletedBlockAsOverdue() {
        block.markCompleted();

        assertFalse(block.checkAndFlagOverdue(LocalDateTime.of(2026, 12, 14, 15, 0)));
        assertEquals(ExecutionStatus.COMPLETED, block.getExecutionStatus());
    }

    @Test
    @DisplayName("Rescheduling updates date, time, and status to RESCHEDULED")
    void shouldRescheduleBlockAndSetRescheduledStatus() {
        block.rescheduleTo(LocalDate.of(2026, 12, 15), LocalTime.of(14, 0));

        assertEquals(LocalDate.of(2026, 12, 15), block.getScheduledDate());
        assertEquals(LocalTime.of(14, 0), block.getStartTime());
        assertEquals(ExecutionStatus.RESCHEDULED, block.getExecutionStatus());
    }

    @Test
    @DisplayName("UC-05: Starts, pauses, resumes, and completes a linked PomodoroSession")
    void shouldTrackPomodoroLifecycleFromStartToComplete() {
        PomodoroSession session = block.startPomodoro("POM-1", 25, 5);

        assertNotNull(session);
        assertSame(session, block.findPomodoroById("POM-1"));
        assertFalse(session.isCompleted());
        assertFalse(session.isPaused());

        int elapsed = session.pauseTimer();
        assertEquals(0, elapsed);
        assertTrue(session.isPaused());

        int remaining = session.resumeTimer();
        assertEquals(25 * 60, remaining);
        assertFalse(session.isPaused());

        session.completeSession();
        assertTrue(session.isCompleted());
        assertFalse(session.isPaused());
    }

    @Test
    @DisplayName("Returns null when searching for an unknown PomodoroSession ID")
    void shouldReturnNullForUnknownPomodoroId() {
        assertNull(block.findPomodoroById("POM-999"));
    }
}
