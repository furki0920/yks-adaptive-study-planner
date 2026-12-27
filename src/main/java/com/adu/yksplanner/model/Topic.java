/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : Represents a single YKS curriculum topic and its completion state.
 */
package com.adu.yksplanner.model;

public class Topic {

    private final String topicId;
    private final String topicName;
    private final String subjectName;
    private final ExamType examType;
    private boolean completionStatus;

    public Topic(String topicId, String topicName, String subjectName, ExamType examType) {
        this.topicId = topicId;
        this.topicName = topicName;
        this.subjectName = subjectName;
        this.examType = examType;
        this.completionStatus = false;
    }

    public void updateStatus(boolean isCompleted) {
        this.completionStatus = isCompleted;
    }

    public boolean isCompleted() {
        return completionStatus;
    }

    public String getTopicId() {
        return topicId;
    }

    public String getTopicName() {
        return topicName;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public ExamType getExamType() {
        return examType;
    }
}
