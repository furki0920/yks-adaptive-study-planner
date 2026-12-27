/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : TDD unit tests for StudySchedule (BR-03, BR-04) and ScheduleTemplate merge/overwrite (UC-03).
 */
package com.adu.yksplanner;

import com.adu.yksplanner.model.ExamTrack;
import com.adu.yksplanner.model.ExamType;
import com.adu.yksplanner.model.ExecutionStatus;
import com.adu.yksplanner.model.OverlapResolutionMode;
import com.adu.yksplanner.model.ScheduleTemplate;
import com.adu.yksplanner.model.StudyBlock;
import com.adu.yksplanner.model.StudySchedule;
import com.adu.yksplanner.model.TemplateSlot;
import com.adu.yksplanner.model.Topic;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StudyScheduleAndTemplateTest {

    private StudySchedule schedule;
    private Topic math;
    private Topic physics;

    @BeforeEach
    void setup() {
        schedule = new StudySchedule("SCH-1", 360);
        math = new Topic("TOP-1", "Derivatives", "Mathematics", ExamType.AYT);
        physics = new Topic("TOP-2", "Vectors", "Physics", ExamType.AYT);
    }

    @Test
    @DisplayName("BR-03: Rejects adding an overlapping study block")
    void shouldRejectOverlappingBlockOnAdd() {
        StudyBlock first = new StudyBlock("BLK-1", LocalDate.of(2026, 12, 14), LocalTime.of(10, 0), 60, math);
        StudyBlock overlapping = new StudyBlock("BLK-2", LocalDate.of(2026, 12, 14), LocalTime.of(10, 30), 60, physics);
        StudyBlock adjacent = new StudyBlock("BLK-3", LocalDate.of(2026, 12, 14), LocalTime.of(11, 0), 60, physics);

        schedule.addBlock(first);

        assertThrows(IllegalStateException.class, () -> schedule.addBlock(overlapping));
        assertDoesNotThrow(() -> schedule.addBlock(adjacent));
        assertEquals(2, schedule.getBlocks().size());
    }

    @Test
    @DisplayName("BR-03: Rescheduling checks overlaps excluding the block itself")
    void shouldAllowReschedulingToFreeSlotAndRejectOverlap() {
        StudyBlock b1 = new StudyBlock("BLK-1", LocalDate.of(2026, 12, 14), LocalTime.of(10, 0), 60, math);
        StudyBlock b2 = new StudyBlock("BLK-2", LocalDate.of(2026, 12, 14), LocalTime.of(12, 0), 60, physics);
        schedule.addBlock(b1);
        schedule.addBlock(b2);

        assertThrows(IllegalStateException.class,
                () -> schedule.rescheduleBlock("BLK-1", LocalDate.of(2026, 12, 14), LocalTime.of(12, 30)));

        schedule.rescheduleBlock("BLK-1", LocalDate.of(2026, 12, 14), LocalTime.of(10, 30));
        assertEquals(LocalTime.of(10, 30), b1.getStartTime());
        assertEquals(ExecutionStatus.RESCHEDULED, b1.getExecutionStatus());
    }

    @Test
    @DisplayName("BR-04: Flags overdue blocks and returns daily blocks sorted by start time")
    void shouldFlagOverdueBlocksAndSortBlocksForDate() {
        StudyBlock late = new StudyBlock("BLK-LATE", LocalDate.of(2026, 12, 14), LocalTime.of(15, 0), 60, physics);
        StudyBlock early = new StudyBlock("BLK-EARLY", LocalDate.of(2026, 12, 14), LocalTime.of(9, 0), 60, math);
        schedule.addBlock(late);
        schedule.addBlock(early);

        List<StudyBlock> daily = schedule.getBlocksForDate(LocalDate.of(2026, 12, 14));
        assertEquals("BLK-EARLY", daily.get(0).getBlockId());
        assertEquals("BLK-LATE", daily.get(1).getBlockId());

        List<StudyBlock> overdue = schedule.checkAndFlagOverdueBlocks(LocalDateTime.of(2026, 12, 14, 11, 0));
        assertEquals(1, overdue.size());
        assertEquals("BLK-EARLY", overdue.get(0).getBlockId());
        assertEquals(1, schedule.getOverdueBlocks().size());
    }

    @Test
    @DisplayName("UC-03: MERGE mode skips overlapping template slots and adds non-overlapping ones")
    void shouldMergeTemplateSkippingOverlappingSlots() {
        LocalDate monday = LocalDate.of(2026, 12, 14);
        schedule.addBlock(new StudyBlock("BLK-EX", monday, LocalTime.of(10, 0), 60, math));

        ScheduleTemplate template = new ScheduleTemplate("TPL-1", "Numeric Weekly", ExamTrack.NUMERIC);
        template.addSlot(new TemplateSlot(DayOfWeek.MONDAY, LocalTime.of(10, 30), 60, physics));
        template.addSlot(new TemplateSlot(DayOfWeek.WEDNESDAY, LocalTime.of(14, 0), 90, math));

        int added = schedule.applyTemplate(template, monday, OverlapResolutionMode.MERGE);

        assertEquals(1, added);
        assertEquals(2, schedule.getBlocks().size());
        assertNotNull(schedule.findBlockById("BLK-EX"));
    }

    @Test
    @DisplayName("UC-03: OVERWRITE mode replaces overlapping planned blocks but preserves completed ones")
    void shouldOverwritePlannedOverlappingSlotsWhilePreservingCompleted() {
        LocalDate monday = LocalDate.of(2026, 12, 14);
        StudyBlock planned = new StudyBlock("BLK-P", monday, LocalTime.of(10, 0), 60, math);
        StudyBlock completed = new StudyBlock("BLK-C", monday.plusDays(2), LocalTime.of(14, 0), 60, physics);
        completed.markCompleted();
        schedule.addBlock(planned);
        schedule.addBlock(completed);

        ScheduleTemplate template = new ScheduleTemplate("TPL-2", "Intensive Plan", ExamTrack.NUMERIC);
        template.addSlot(new TemplateSlot(DayOfWeek.MONDAY, LocalTime.of(10, 30), 60, physics));
        template.addSlot(new TemplateSlot(DayOfWeek.WEDNESDAY, LocalTime.of(14, 0), 60, math));
        template.addSlot(new TemplateSlot(DayOfWeek.FRIDAY, LocalTime.of(9, 0), 45, math));

        int added = schedule.applyTemplate(template, monday, OverlapResolutionMode.OVERWRITE);

        assertEquals(2, added);
        assertNull(schedule.findBlockById("BLK-P"));
        assertNotNull(schedule.findBlockById("BLK-C"));
        assertEquals(ExecutionStatus.COMPLETED, schedule.findBlockById("BLK-C").getExecutionStatus());
        assertEquals(3, schedule.getBlocks().size());
    }

    @Test
    @DisplayName("Computes total daily minutes and completion percentage")
    void shouldCalculateCompletionPercentageAndDailyMinutes() {
        LocalDate monday = LocalDate.of(2026, 12, 14);
        StudyBlock b1 = new StudyBlock("BLK-1", monday, LocalTime.of(9, 0), 60, math);
        StudyBlock b2 = new StudyBlock("BLK-2", monday, LocalTime.of(11, 0), 90, physics);
        b1.markCompleted();
        schedule.addBlock(b1);
        schedule.addBlock(b2);

        assertEquals(150, schedule.getTotalMinutesForDate(monday));
        assertEquals(60, schedule.getTotalCompletedMinutes());
        assertEquals(50.0, schedule.getCompletionPercentage(), 0.001);
    }
}