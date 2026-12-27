/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : GRASP Controller coordinating domain model operations, Smart Recovery strategy, observers, and OpenPDF export.
 */
package com.adu.yksplanner.controller;

import com.adu.yksplanner.model.MockExamResult;
import com.adu.yksplanner.model.NotificationMode;
import com.adu.yksplanner.model.OverlapResolutionMode;
import com.adu.yksplanner.model.PomodoroSession;
import com.adu.yksplanner.model.ScheduleTemplate;
import com.adu.yksplanner.model.Student;
import com.adu.yksplanner.model.StudyBlock;
import com.adu.yksplanner.model.Topic;
import com.adu.yksplanner.observer.StudyEventObserver;
import com.adu.yksplanner.strategy.ReschedulingStrategy;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class StudyPlannerController {

    private final Student student;
    private ReschedulingStrategy reschedulingStrategy;
    private final List<StudyEventObserver> observers;

    public StudyPlannerController(Student student, ReschedulingStrategy reschedulingStrategy) {
        if (student == null || reschedulingStrategy == null) {
            throw new IllegalArgumentException("Student and rescheduling strategy must not be null.");
        }
        this.student = student;
        this.reschedulingStrategy = reschedulingStrategy;
        this.observers = new ArrayList<>();
    }

    public void registerObserver(StudyEventObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(StudyEventObserver observer) {
        observers.remove(observer);
    }

    public void setReschedulingStrategy(ReschedulingStrategy reschedulingStrategy) {
        if (reschedulingStrategy == null) {
            throw new IllegalArgumentException("Rescheduling strategy must not be null.");
        }
        this.reschedulingStrategy = reschedulingStrategy;
    }

    public StudyBlock scheduleStudyBlock(String blockId, LocalDate date, LocalTime startTime, int durationMinutes, String topicId) {
        Topic topic = student.getTopicBacklog().findTopicById(topicId);
        if (topic == null) {
            throw new IllegalArgumentException("Topic not found: " + topicId);
        }
        StudyBlock block = new StudyBlock(blockId, date, startTime, durationMinutes, topic);
        student.getStudySchedule().addBlock(block);
        notifyScheduleChanged("Scheduled block " + blockId + " for " + topic.getTopicName() + ".");
        return block;
    }

    public int applyScheduleTemplate(ScheduleTemplate template, LocalDate weekStartDate, OverlapResolutionMode mode) {
        int added = student.getStudySchedule().applyTemplate(template, weekStartDate, mode);
        notifyScheduleChanged("Applied template " + template.getTemplateName() + " (" + mode + "), added " + added + " blocks.");
        return added;
    }

    public void completeStudyBlock(String blockId) {
        StudyBlock block = student.getStudySchedule().findBlockById(blockId);
        if (block == null) {
            throw new IllegalArgumentException("Study block not found: " + blockId);
        }
        block.markCompleted();
        if (block.getCoveredTopic() != null) {
            student.getTopicBacklog().markTopicCompleted(block.getCoveredTopic().getTopicId());
        }
        notifyBlockCompleted(block);
    }

    public List<StudyBlock> checkOverdueBlocks(LocalDateTime now) {
        List<StudyBlock> newlyOverdue = student.getStudySchedule().checkAndFlagOverdueBlocks(now);
        for (StudyBlock block : newlyOverdue) {
            notifyBlockOverdue(block);
        }
        return newlyOverdue;
    }

    public int recoverOverdueBlocks(LocalDate startDate) {
        List<StudyBlock> overdue = student.getStudySchedule().getOverdueBlocks();
        int count = reschedulingStrategy.rescheduleOverdueBlocks(student.getStudySchedule(), overdue, startDate);
        if (count > 0) {
            notifyScheduleChanged("Smart recovery rescheduled " + count + " overdue blocks starting from " + startDate + ".");
        }
        return count;
    }

    public PomodoroSession startPomodoroForBlock(String blockId, String sessionId, int workMinutes, int breakMinutes) {
        StudyBlock block = student.getStudySchedule().findBlockById(blockId);
        if (block == null) {
            throw new IllegalArgumentException("Study block not found: " + blockId);
        }
        return block.startPomodoro(sessionId, workMinutes, breakMinutes);
    }

    public void completePomodoroAndBlock(String blockId, String sessionId) {
        StudyBlock block = student.getStudySchedule().findBlockById(blockId);
        if (block == null) {
            throw new IllegalArgumentException("Study block not found: " + blockId);
        }
        PomodoroSession session = block.findPomodoroById(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Pomodoro session not found: " + sessionId);
        }
        session.completeSession();
        completeStudyBlock(blockId);
    }

    public MockExamResult recordMockExam(MockExamResult examResult) {
        if (examResult == null) {
            throw new IllegalArgumentException("Mock exam result must not be null.");
        }
        student.addMockExam(examResult);
        notifyScheduleChanged("Recorded " + examResult.getExamType() + " mock exam "
                + examResult.getExamId() + " (net: " + examResult.getTotalNet() + ").");
        return examResult;
    }

    public List<Topic> getRecommendedTopics() {
        return student.getAvailableTopicsForTrack();
    }

    public Path exportWeeklySchedulePdf(LocalDate weekStartDate, Path outputPath) throws IOException {
        if (weekStartDate == null || outputPath == null) {
            throw new IllegalArgumentException("Week start date and output path must not be null.");
        }
        if (outputPath.getParent() != null) {
            Files.createDirectories(outputPath.getParent());
        }

        try (OutputStream out = Files.newOutputStream(outputPath)) {
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();
            document.add(new Paragraph("YKS Adaptive Study Planner - Weekly Schedule"));
            document.add(new Paragraph("Student: " + student.getFullName() + " | Track: " + student.getTargetTrack()));
            document.add(new Paragraph("Week Starting: " + weekStartDate));
            document.add(new Paragraph(" "));

            for (int i = 0; i < 7; i++) {
                LocalDate date = weekStartDate.plusDays(i);
                document.add(new Paragraph(date + " (" + date.getDayOfWeek() + ")"));
                List<StudyBlock> blocks = student.getStudySchedule().getBlocksForDate(date);
                if (blocks.isEmpty()) {
                    document.add(new Paragraph("  (No scheduled blocks)"));
                } else {
                    for (StudyBlock block : blocks) {
                        String topicName = block.getCoveredTopic() != null
                                ? block.getCoveredTopic().getTopicName()
                                : "General Study";
                        document.add(new Paragraph("  " + block.getStartTime()
                                + " | " + block.getDurationInMinutes() + " min"
                                + " | " + topicName
                                + " [" + block.getExecutionStatus() + "]"));
                    }
                }
            }
            document.close();
        }
        return outputPath;
    }

    private void notifyBlockOverdue(StudyBlock block) {
        NotificationMode mode = student.getNotificationMode();
        for (StudyEventObserver observer : observers) {
            observer.onBlockOverdue(block, mode);
        }
    }

    private void notifyBlockCompleted(StudyBlock block) {
        NotificationMode mode = student.getNotificationMode();
        for (StudyEventObserver observer : observers) {
            observer.onBlockCompleted(block, mode);
        }
    }

    private void notifyScheduleChanged(String message) {
        NotificationMode mode = student.getNotificationMode();
        for (StudyEventObserver observer : observers) {
            observer.onScheduleChanged(message, mode);
        }
    }
}