/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : TDD unit tests for ReschedulingStrategy implementations (UC-04) and NotificationService observer (BR-04).
 */
package com.adu.yksplanner;

import com.adu.yksplanner.model.ExamType;
import com.adu.yksplanner.model.ExecutionStatus;
import com.adu.yksplanner.model.NotificationMode;
import com.adu.yksplanner.model.StudyBlock;
import com.adu.yksplanner.model.StudySchedule;
import com.adu.yksplanner.model.Topic;
import com.adu.yksplanner.observer.NotificationService;
import com.adu.yksplanner.strategy.EarliestSlotReschedulingStrategy;
import com.adu.yksplanner.strategy.LoadBalancedReschedulingStrategy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StrategyAndObserverTest {

    @Test
    @DisplayName("UC-04: EarliestSlot strategy moves overdue blocks to earliest free slot respecting daily capacity")
    void shouldRescheduleOverdueBlocksToEarliestAvailableSlots() {
        StudySchedule schedule = new StudySchedule("SCH-1", 120);
        Topic math = new Topic("T-1", "Derivatives", "Mathematics", ExamType.AYT);
        Topic physics = new Topic("T-2", "Vectors", "Physics", ExamType.AYT);

        StudyBlock existing = new StudyBlock("BLK-EX", LocalDate.of(2026, 12, 15), LocalTime.of(8, 0), 60, math);
        StudyBlock ov1 = new StudyBlock("BLK-OV1", LocalDate.of(2026, 12, 14), LocalTime.of(9, 0), 60, math);
        StudyBlock ov2 = new StudyBlock("BLK-OV2", LocalDate.of(2026, 12, 14), LocalTime.of(11, 0), 60, physics);
        schedule.addBlock(existing);
        schedule.addBlock(ov1);
        schedule.addBlock(ov2);
        schedule.checkAndFlagOverdueBlocks(LocalDateTime.of(2026, 12, 14, 15, 0));

        EarliestSlotReschedulingStrategy strategy = new EarliestSlotReschedulingStrategy();
        int moved = strategy.rescheduleOverdueBlocks(schedule, schedule.getOverdueBlocks(), LocalDate.of(2026, 12, 15));

        assertEquals(2, moved);
        assertEquals(LocalDate.of(2026, 12, 15), ov1.getScheduledDate());
        assertEquals(LocalTime.of(9, 0), ov1.getStartTime());
        assertEquals(ExecutionStatus.RESCHEDULED, ov1.getExecutionStatus());

        assertEquals(LocalDate.of(2026, 12, 16), ov2.getScheduledDate());
        assertEquals(LocalTime.of(8, 0), ov2.getStartTime());
        assertEquals(ExecutionStatus.RESCHEDULED, ov2.getExecutionStatus());
    }

    @Test
    @DisplayName("EarliestSlot strategy skips non-overdue blocks and leaves unplaceable blocks overdue")
    void shouldSkipCompletedAndUnplaceableBlocks() {
        StudySchedule schedule = new StudySchedule("SCH-2", 60);
        Topic math = new Topic("T-1", "Limits", "Mathematics", ExamType.AYT);

        StudyBlock completed = new StudyBlock("BLK-DONE", LocalDate.of(2026, 12, 14), LocalTime.of(9, 0), 60, math);
        completed.markCompleted();
        StudyBlock tooLong = new StudyBlock("BLK-LONG", LocalDate.of(2026, 12, 14), LocalTime.of(11, 0), 90, math);
        schedule.addBlock(completed);
        schedule.addBlock(tooLong);
        schedule.checkAndFlagOverdueBlocks(LocalDateTime.of(2026, 12, 14, 16, 0));

        EarliestSlotReschedulingStrategy strategy = new EarliestSlotReschedulingStrategy();
        int moved = strategy.rescheduleOverdueBlocks(schedule, List.of(completed, tooLong), LocalDate.of(2026, 12, 15));

        assertEquals(0, moved);
        assertEquals(ExecutionStatus.COMPLETED, completed.getExecutionStatus());
        assertEquals(ExecutionStatus.OVERDUE, tooLong.getExecutionStatus());
    }

    @Test
    @DisplayName("UC-04: LoadBalanced strategy picks the least-loaded day in horizon and breaks ties by earliest date")
    void shouldBalanceOverdueBlocksAcrossUpcomingDays() {
        StudySchedule schedule = new StudySchedule("SCH-3", 240);
        Topic math = new Topic("T-1", "Integrals", "Mathematics", ExamType.AYT);

        schedule.addBlock(new StudyBlock("BLK-D1", LocalDate.of(2026, 12, 15), LocalTime.of(8, 0), 120, math));
        schedule.addBlock(new StudyBlock("BLK-D2", LocalDate.of(2026, 12, 16), LocalTime.of(8, 0), 60, math));
        StudyBlock ov1 = new StudyBlock("BLK-OV1", LocalDate.of(2026, 12, 14), LocalTime.of(9, 0), 60, math);
        StudyBlock ov2 = new StudyBlock("BLK-OV2", LocalDate.of(2026, 12, 14), LocalTime.of(11, 0), 60, math);
        schedule.addBlock(ov1);
        schedule.addBlock(ov2);
        schedule.checkAndFlagOverdueBlocks(LocalDateTime.of(2026, 12, 14, 18, 0));

        LoadBalancedReschedulingStrategy strategy =
                new LoadBalancedReschedulingStrategy(3, LocalTime.of(8, 0), LocalTime.of(22, 0), 30);
        int moved = strategy.rescheduleOverdueBlocks(schedule, schedule.getOverdueBlocks(), LocalDate.of(2026, 12, 15));

        assertEquals(2, moved);
        assertEquals(LocalDate.of(2026, 12, 17), ov1.getScheduledDate());
        assertEquals(LocalTime.of(8, 0), ov1.getStartTime());
        assertEquals(LocalDate.of(2026, 12, 16), ov2.getScheduledDate());
        assertEquals(LocalTime.of(9, 0), ov2.getStartTime());
    }

    @Test
    @DisplayName("NotificationService formats STRICT and FLEXIBLE alerts and suppresses SILENT mode")
    void shouldRespectNotificationModes() {
        NotificationService service = new NotificationService();
        Topic math = new Topic("T-1", "Derivatives", "Mathematics", ExamType.AYT);
        StudyBlock block = new StudyBlock("BLK-1", LocalDate.of(2026, 12, 14), LocalTime.of(10, 0), 60, math);

        service.onBlockOverdue(block, NotificationMode.STRICT);
        service.onBlockOverdue(block, NotificationMode.FLEXIBLE);
        service.onBlockOverdue(block, NotificationMode.SILENT);
        service.onBlockCompleted(block, NotificationMode.SILENT);
        service.onScheduleChanged("Added slot", NotificationMode.FLEXIBLE);

        assertEquals(3, service.getNotificationCount());
        assertTrue(service.getNotifications().get(0).contains("[STRICT]"));
        assertTrue(service.getNotifications().get(1).contains("[FLEXIBLE]"));
        assertTrue(service.getNotifications().get(2).contains("Added slot"));
    }

    @Test
    @DisplayName("NotificationService clears stored notifications")
    void shouldClearNotifications() {
        NotificationService service = new NotificationService();
        service.onScheduleChanged("Template applied", NotificationMode.STRICT);
        assertEquals(1, service.getNotificationCount());

        service.clearNotifications();
        assertEquals(0, service.getNotificationCount());
    }
}