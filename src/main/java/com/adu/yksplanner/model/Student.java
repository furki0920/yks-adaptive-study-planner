/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : Root aggregate representing a YKS student with track, backlog, schedule, and mock exam history.
 */
package com.adu.yksplanner.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Student {

    private final String studentId;
    private final String fullName;
    private ExamTrack targetTrack;
    private NotificationMode notificationMode;
    private final TopicBacklog topicBacklog;
    private final StudySchedule studySchedule;
    private final List<MockExamResult> mockExams;

    public Student(String studentId, String fullName, ExamTrack targetTrack, TopicBacklog topicBacklog, StudySchedule studySchedule) {
        if (targetTrack == null || topicBacklog == null || studySchedule == null) {
            throw new IllegalArgumentException("Target track, backlog, and schedule must not be null.");
        }
        this.studentId = studentId;
        this.fullName = fullName;
        this.targetTrack = targetTrack;
        this.notificationMode = NotificationMode.STRICT;
        this.topicBacklog = topicBacklog;
        this.studySchedule = studySchedule;
        this.mockExams = new ArrayList<>();
    }

    public void addMockExam(MockExamResult exam) {
        if (exam != null) {
            mockExams.add(exam);
        }
    }

    public double getAverageNetByExamType(ExamType examType) {
        double sum = 0.0;
        int count = 0;
        for (MockExamResult exam : mockExams) {
            if (exam.getExamType() == examType) {
                sum += exam.getTotalNet();
                count++;
            }
        }
        return count == 0 ? 0.0 : sum / count;
    }

    public MockExamResult getLatestMockExam(ExamType examType) {
        return mockExams.stream()
                .filter(e -> e.getExamType() == examType)
                .max(Comparator.comparing(MockExamResult::getExamDate))
                .orElse(null);
    }

    public List<Topic> getAvailableTopicsForTrack() {
        return topicBacklog.filterByTrack(targetTrack);
    }

    public String getStudentId() {
        return studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public ExamTrack getTargetTrack() {
        return targetTrack;
    }

    public void setTargetTrack(ExamTrack targetTrack) {
        if (targetTrack != null) {
            this.targetTrack = targetTrack;
        }
    }

    public NotificationMode getNotificationMode() {
        return notificationMode;
    }

    public void setNotificationMode(NotificationMode notificationMode) {
        if (notificationMode != null) {
            this.notificationMode = notificationMode;
        }
    }

    public TopicBacklog getTopicBacklog() {
        return topicBacklog;
    }

    public StudySchedule getStudySchedule() {
        return studySchedule;
    }

    public List<MockExamResult> getMockExams() {
        return Collections.unmodifiableList(mockExams);
    }
}