/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : Stores and filters YKS topics by exam track (BR-01, BR-06).
 */
package com.adu.yksplanner.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class TopicBacklog {

    private final String backlogId;
    private int totalTopicCount;
    private final List<Topic> topics;

    public TopicBacklog(String backlogId) {
        this.backlogId = backlogId;
        this.topics = new ArrayList<>();
        this.totalTopicCount = 0;
    }

    public void addTopic(Topic topic) {
        if (topic != null) {
            topics.add(topic);
            totalTopicCount = topics.size();
        }
    }

    public List<Topic> filterByTrack(ExamTrack track) {
        List<Topic> result = new ArrayList<>();
        if (track == null) {
            return result;
        }
        for (Topic topic : topics) {
            if (!topic.isCompleted() && matchesTrack(topic, track)) {
                result.add(topic);
            }
        }
        return result;
    }

    private boolean matchesTrack(Topic topic, ExamTrack track) {
        ExamType type = topic.getExamType();
        if (type == ExamType.TYT) {
            return true;
        }
        if (track == ExamTrack.LANGUAGE) {
            return type == ExamType.YDT;
        }
        if (type != ExamType.AYT) {
            return false;
        }

        String subject = topic.getSubjectName().toLowerCase(Locale.ROOT);
        return switch (track) {
            case NUMERIC -> subject.equals("mathematics")
                    || subject.equals("geometry")
                    || subject.equals("physics")
                    || subject.equals("chemistry")
                    || subject.equals("biology");
            case EQUAL_WEIGHT -> subject.equals("mathematics")
                    || subject.equals("geometry")
                    || subject.equals("literature")
                    || subject.equals("history")
                    || subject.equals("geography");
            case VERBAL -> subject.equals("literature")
                    || subject.equals("history")
                    || subject.equals("geography")
                    || subject.equals("philosophy")
                    || subject.equals("religious culture");
            case LANGUAGE -> false;
        };
    }

    public Topic findTopicById(String topicId) {
        if (topicId == null) {
            return null;
        }
        for (Topic topic : topics) {
            if (topicId.equals(topic.getTopicId())) {
                return topic;
            }
        }
        return null;
    }

    public void markTopicCompleted(String topicId) {
        Topic topic = findTopicById(topicId);
        if (topic != null) {
            topic.updateStatus(true);
        }
    }

    public int getRemainingCount() {
        int count = 0;
        for (Topic topic : topics) {
            if (!topic.isCompleted()) {
                count++;
            }
        }
        return count;
    }

    public int getCompletedCount() {
        int count = 0;
        for (Topic topic : topics) {
            if (topic.isCompleted()) {
                count++;
            }
        }
        return count;
    }

    public int getTotalTopicCount() {
        return totalTopicCount;
    }

    public String getBacklogId() {
        return backlogId;
    }

    public List<Topic> getTopics() {
        return Collections.unmodifiableList(topics);
    }
}
