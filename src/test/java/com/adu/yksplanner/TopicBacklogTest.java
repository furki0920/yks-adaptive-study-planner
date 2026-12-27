/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : TDD unit tests for TopicBacklog filtering (BR-01) and completion deduction (BR-06).
 */
package com.adu.yksplanner;

import com.adu.yksplanner.model.ExamTrack;
import com.adu.yksplanner.model.ExamType;
import com.adu.yksplanner.model.Topic;
import com.adu.yksplanner.model.TopicBacklog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TopicBacklogTest {

    private TopicBacklog backlog;

    @BeforeEach
    void setup() {
        backlog = new TopicBacklog("BKL-01");
        backlog.addTopic(new Topic("TOP-001", "Paragraph", "Turkish", ExamType.TYT));
        backlog.addTopic(new Topic("TOP-002", "Derivatives", "Mathematics", ExamType.AYT));
        backlog.addTopic(new Topic("TOP-003", "Electrostatics", "Physics", ExamType.AYT));
        backlog.addTopic(new Topic("TOP-004", "Turkish Literature", "Literature", ExamType.AYT));
        backlog.addTopic(new Topic("TOP-005", "Ottoman History", "History", ExamType.AYT));
        backlog.addTopic(new Topic("TOP-006", "Reading Comprehension", "English", ExamType.YDT));
    }

    @Test
    @DisplayName("BR-01: Numeric track returns TYT and Numeric AYT topics only")
    void shouldFilterTopicsForNumericTrack() {
        List<Topic> filtered = backlog.filterByTrack(ExamTrack.NUMERIC);
        List<String> ids = filtered.stream().map(Topic::getTopicId).toList();

        assertEquals(3, filtered.size());
        assertTrue(ids.containsAll(List.of("TOP-001", "TOP-002", "TOP-003")));
    }

    @Test
    @DisplayName("BR-01: Equal Weight track returns TYT and Equal Weight AYT topics only")
    void shouldFilterTopicsForEqualWeightTrack() {
        List<Topic> filtered = backlog.filterByTrack(ExamTrack.EQUAL_WEIGHT);
        List<String> ids = filtered.stream().map(Topic::getTopicId).toList();

        assertEquals(4, filtered.size());
        assertTrue(ids.containsAll(List.of("TOP-001", "TOP-002", "TOP-004", "TOP-005")));
    }

    @Test
    @DisplayName("BR-01: Verbal track returns TYT and Verbal AYT topics only")
    void shouldFilterTopicsForVerbalTrack() {
        List<Topic> filtered = backlog.filterByTrack(ExamTrack.VERBAL);
        List<String> ids = filtered.stream().map(Topic::getTopicId).toList();

        assertEquals(3, filtered.size());
        assertTrue(ids.containsAll(List.of("TOP-001", "TOP-004", "TOP-005")));
    }

    @Test
    @DisplayName("BR-01: Language track returns TYT and YDT topics only")
    void shouldFilterTopicsForLanguageTrack() {
        List<Topic> filtered = backlog.filterByTrack(ExamTrack.LANGUAGE);
        List<String> ids = filtered.stream().map(Topic::getTopicId).toList();

        assertEquals(2, filtered.size());
        assertTrue(ids.containsAll(List.of("TOP-001", "TOP-006")));
    }

    @Test
    @DisplayName("BR-06: Marking a topic completed reduces remaining count and excludes it from filtering")
    void shouldDeductBacklogWhenTopicIsMarkedCompleted() {
        assertEquals(6, backlog.getTotalTopicCount());
        assertEquals(6, backlog.getRemainingCount());
        assertEquals(0, backlog.getCompletedCount());

        backlog.markTopicCompleted("TOP-002");

        assertTrue(backlog.findTopicById("TOP-002").isCompleted());
        assertEquals(5, backlog.getRemainingCount());
        assertEquals(1, backlog.getCompletedCount());

        List<String> remainingNumericIds = backlog.filterByTrack(ExamTrack.NUMERIC)
                .stream()
                .map(Topic::getTopicId)
                .toList();
        assertEquals(2, remainingNumericIds.size());
        assertFalse(remainingNumericIds.contains("TOP-002"));
    }

    @Test
    @DisplayName("Lookup returns null when topic ID does not exist")
    void shouldReturnNullForUnknownTopicId() {
        assertNull(backlog.findTopicById("TOP-999"));
    }
}
