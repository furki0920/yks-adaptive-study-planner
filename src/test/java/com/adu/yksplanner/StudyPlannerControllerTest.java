/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : TDD integration tests for StudyPlannerController workflows (UC-01 to UC-06) and OpenPDF export.
 */
package com.adu.yksplanner;

import com.adu.yksplanner.controller.StudyPlannerController;
import com.adu.yksplanner.model.ExamTrack;
import com.adu.yksplanner.model.ExamType;
import com.adu.yksplanner.model.ExecutionStatus;
import com.adu.yksplanner.model.MockExamResult;
import com.adu.yksplanner.model.NotificationMode;
import com.adu.yksplanner.model.OverlapResolutionMode;
import com.adu.yksplanner.model.PomodoroSession;
import com.adu.yksplanner.model.ScheduleTemplate;
import com.adu.yksplanner.model.Student;
import com.adu.yksplanner.model.StudyBlock;
import com.adu.yksplanner.model.StudySchedule;
import com.adu.yksplanner.model.TemplateSlot;
import com.adu.yksplanner.model.Topic;
import com.adu.yksplanner.model.TopicBacklog;
import com.adu.yksplanner.observer.NotificationService;
import com.adu.yksplanner.strategy.EarliestSlotReschedulingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StudyPlannerControllerTest {

    private TopicBacklog backlog;
    private StudySchedule schedule;
    private Student student;
    private NotificationService notifications;
    private StudyPlannerController controller;

    @BeforeEach
    void setup() {
        backlog = new TopicBacklog("BKL-1");
        backlog.addTopic(new Topic("TOP-1", "Derivatives", "Mathematics", ExamType.AYT));
        backlog.addTopic(new Topic("TOP-2", "Vectors", "Physics", ExamType.AYT));
        backlog.addTopic(new Topic("TOP-3", "Turkish Literature", "Literature", ExamType.AYT));

        schedule = new StudySchedule("SCH-1", 240);
        student = new Student("231805059", "Furkan Akca", ExamTrack.NUMERIC, backlog, schedule);
        student.setNotificationMode(NotificationMode.STRICT);

        notifications = new NotificationService();
        controller = new StudyPlannerController(student, new EarliestSlotReschedulingStrategy());
        controller.registerObserver(notifications);
    }

    @Test
    @DisplayName("UC-01 / BR-03: Schedules a valid block, notifies observer, and rejects invalid topic or overlap")
    void shouldScheduleValidBlockAndRejectInvalidTopicOrOverlap() {
        StudyBlock created = controller.scheduleStudyBlock(
                "BLK-1", LocalDate.of(2026, 12, 14), LocalTime.of(10, 0), 60, "TOP-1");

        assertNotNull(created);
        assertEquals(1, schedule.getBlocks().size());
        assertEquals(1, notifications.getNotificationCount());

        assertThrows(IllegalArgumentException.class, () ->
                controller.scheduleStudyBlock("BLK-BAD", LocalDate.of(2026, 12, 14), LocalTime.of(12, 0), 60, "TOP-999"));
        assertThrows(IllegalStateException.class, () ->
                controller.scheduleStudyBlock("BLK-DUP", LocalDate.of(2026, 12, 14), LocalTime.of(10, 30), 60, "TOP-2"));
    }

    @Test
    @DisplayName("UC-03: Applies a ScheduleTemplate and notifies observer")
    void shouldApplyTemplateAndNotifyObserver() {
        ScheduleTemplate template = new ScheduleTemplate("TPL-1", "Numeric Core", ExamTrack.NUMERIC);
        template.addSlot(new TemplateSlot(DayOfWeek.MONDAY, LocalTime.of(9, 0), 60, backlog.findTopicById("TOP-1")));
        template.addSlot(new TemplateSlot(DayOfWeek.TUESDAY, LocalTime.of(9, 0), 60, backlog.findTopicById("TOP-2")));

        int added = controller.applyScheduleTemplate(template, LocalDate.of(2026, 12, 14), OverlapResolutionMode.MERGE);

        assertEquals(2, added);
        assertEquals(2, schedule.getBlocks().size());
        assertEquals(1, notifications.getNotificationCount());
        assertTrue(notifications.getNotifications().get(0).contains("Numeric Core"));
    }

    @Test
    @DisplayName("BR-06: Completing a StudyBlock deducts the topic from backlog and recommended list")
    void shouldCompleteBlockAndDeductBacklog() {
        assertEquals(2, controller.getRecommendedTopics().size());
        controller.scheduleStudyBlock("BLK-1", LocalDate.of(2026, 12, 14), LocalTime.of(10, 0), 60, "TOP-1");

        controller.completeStudyBlock("BLK-1");

        assertEquals(ExecutionStatus.COMPLETED, schedule.findBlockById("BLK-1").getExecutionStatus());
        assertTrue(backlog.findTopicById("TOP-1").isCompleted());
        assertEquals(1, controller.getRecommendedTopics().size());
        assertTrue(notifications.getNotifications().stream().anyMatch(n -> n.contains("COMPLETED")));
    }

    @Test
    @DisplayName("UC-04 / BR-04: Detects overdue block, notifies observer, and runs smart recovery")
    void shouldDetectAndRecoverOverdueBlocks() {
        controller.scheduleStudyBlock("BLK-1", LocalDate.of(2026, 12, 14), LocalTime.of(9, 0), 60, "TOP-1");

        List<StudyBlock> overdue = controller.checkOverdueBlocks(LocalDateTime.of(2026, 12, 14, 12, 0));
        assertEquals(1, overdue.size());
        assertTrue(notifications.getNotifications().stream().anyMatch(n -> n.contains("OVERDUE")));

        int recovered = controller.recoverOverdueBlocks(LocalDate.of(2026, 12, 15));
        assertEquals(1, recovered);
        assertEquals(ExecutionStatus.RESCHEDULED, schedule.findBlockById("BLK-1").getExecutionStatus());
        assertEquals(LocalDate.of(2026, 12, 15), schedule.findBlockById("BLK-1").getScheduledDate());
    }

    @Test
    @DisplayName("UC-05: Completes a linked PomodoroSession together with its StudyBlock and topic")
    void shouldCompletePomodoroSessionAndStudyBlockTogether() {
        controller.scheduleStudyBlock("BLK-1", LocalDate.of(2026, 12, 14), LocalTime.of(10, 0), 60, "TOP-2");

        PomodoroSession session = controller.startPomodoroForBlock("BLK-1", "POM-1", 25, 5);
        assertFalse(session.isCompleted());

        controller.completePomodoroAndBlock("BLK-1", "POM-1");

        assertTrue(session.isCompleted());
        assertEquals(ExecutionStatus.COMPLETED, schedule.findBlockById("BLK-1").getExecutionStatus());
        assertTrue(backlog.findTopicById("TOP-2").isCompleted());
    }

    @Test
    @DisplayName("Records mock exam results on student profile and notifies observer")
    void shouldRecordMockExamAndNotifyObserver() {
        MockExamResult exam = new MockExamResult("EX-1", ExamType.TYT, LocalDate.of(2026, 12, 14));
        exam.addSubjectScore("Turkish", 32, 4, 4);
        exam.addSubjectScore("Mathematics", 28, 4, 8);

        controller.recordMockExam(exam);

        assertEquals(1, student.getMockExams().size());
        assertEquals(58.0, student.getAverageNetByExamType(ExamType.TYT), 0.001);
        assertTrue(notifications.getNotifications().get(0).contains("EX-1"));
    }

    @Test
    @DisplayName("Exports weekly schedule to a valid PDF file using OpenPDF")
    void shouldExportWeeklyScheduleToPdf(@TempDir Path tempDir) throws IOException {
        controller.scheduleStudyBlock("BLK-1", LocalDate.of(2026, 12, 14), LocalTime.of(10, 0), 60, "TOP-1");
        Path pdfPath = tempDir.resolve("weekly-plan.pdf");

        Path result = controller.exportWeeklySchedulePdf(LocalDate.of(2026, 12, 14), pdfPath);

        assertEquals(pdfPath, result);
        assertTrue(Files.exists(pdfPath));
        assertTrue(Files.size(pdfPath) > 0);
        byte[] header = new byte[4];
        byte[] allBytes = Files.readAllBytes(pdfPath);
        System.arraycopy(allBytes, 0, header, 0, 4);
        assertEquals("%PDF", new String(header, StandardCharsets.US_ASCII));
    }
}