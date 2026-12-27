/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : Stores YKS mock exam subject scores and calculates net analytics (correct - wrong / 4.0).
 */
package com.adu.yksplanner.model;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class MockExamResult {

    private final String examId;
    private final ExamType examType;
    private final LocalDate examDate;
    private final Map<String, Double> subjectNets;

    public MockExamResult(String examId, ExamType examType, LocalDate examDate) {
        if (examType == null || examDate == null) {
            throw new IllegalArgumentException("Exam type and date must not be null.");
        }
        this.examId = examId;
        this.examType = examType;
        this.examDate = examDate;
        this.subjectNets = new LinkedHashMap<>();
    }

    public static double calculateNet(int correct, int wrong) {
        if (correct < 0 || wrong < 0) {
            throw new IllegalArgumentException("Question counts cannot be negative.");
        }
        return correct - (wrong / 4.0);
    }

    public void addSubjectScore(String subjectName, int correct, int wrong, int empty) {
        if (subjectName == null || subjectName.isBlank()) {
            throw new IllegalArgumentException("Subject name must not be empty.");
        }
        if (empty < 0) {
            throw new IllegalArgumentException("Empty question count cannot be negative.");
        }
        double net = calculateNet(correct, wrong);
        subjectNets.put(subjectName, net);
    }

    public double getSubjectNet(String subjectName) {
        return subjectNets.getOrDefault(subjectName, 0.0);
    }

    public double getTotalNet() {
        double total = 0.0;
        for (double net : subjectNets.values()) {
            total += net;
        }
        return total;
    }

    public String getWeakestSubject() {
        String weakest = null;
        double minNet = Double.MAX_VALUE;
        for (Map.Entry<String, Double> entry : subjectNets.entrySet()) {
            if (entry.getValue() < minNet) {
                minNet = entry.getValue();
                weakest = entry.getKey();
            }
        }
        return weakest;
    }

    public String getExamId() {
        return examId;
    }

    public ExamType getExamType() {
        return examType;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public Map<String, Double> getSubjectNets() {
        return Collections.unmodifiableMap(subjectNets);
    }
}