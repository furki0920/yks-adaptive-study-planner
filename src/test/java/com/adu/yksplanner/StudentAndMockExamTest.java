/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : TDD unit tests for MockExamResult net analytics and Student aggregate behavior.
 */
package com.adu.yksplanner;

import com.adu.yksplanner.model.ExamTrack;
import com.adu.yksplanner.model.ExamType;
import com.adu.yksplanner.model.MockExamResult;
import com.adu.yksplanner.model.Student;
import com.adu.yksplanner.model.StudySchedule;
import com.adu.yksplanner.model.Topic;
import com.adu.yksplanner.model.TopicBacklog;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StudentAndMockExamTest {

    @Test
    @DisplayName("Calculates YKS net score using four-wrong-one-right penalty")
    void shouldCalculateYksNetUsingQuarterPenalty() {
        assertEquals(31.0, MockExamResult.calculateNet(32, 4), 0.001);
        assertEquals(28.5, MockExamResult.calculateNet(30, 6), 0.001);
    }

    @Test
    @DisplayName("Rejects negative question counts")
    void shouldThrowExceptionForNegativeQuestionCounts() {
        MockExamResult exam = new MockExamResult("EX-1", ExamType.TYT, LocalDate.of(2026, 12, 10));
        assertThrows(IllegalArgumentException.class, () -> MockExamResult.calculateNet(-1, 2));
        assertThrows(IllegalArgumentException.class, () -> exam.addSubjectScore("Math", 10, 2, -1));
    }

    @Test
    @DisplayName("Calculates total net and identifies the weakest subject")
    void shouldIdentifyWeakestSubjectAndTotalNet() {
        MockExamResult exam = new MockExamResult("EX-1", ExamType.TYT, LocalDate.of(2026, 12, 10));
        exam.addSubjectScore("Turkish", 32, 4, 4);
        exam.addSubjectScore("Mathematics", 20, 8, 12);
        exam.addSubjectScore("Science", 15, 4, 1);

        assertEquals(63.0, exam.getTotalNet(), 0.001);
        assertEquals("Science", exam.getWeakestSubject());
    }

    @Test
    @DisplayName("Computes average and latest mock exam net per exam type")
    void shouldComputeAverageAndLatestMockExamPerType() {
        TopicBacklog backlog = new TopicBacklog("BKL-1");
        StudySchedule schedule = new StudySchedule("SCH-1");
        Student student = new Student("231805059", "Furkan Akca", ExamTrack.NUMERIC, backlog, schedule);

        MockExamResult tyt1 = new MockExamResult("EX-1", ExamType.TYT, LocalDate.of(2026, 12, 1));
        tyt1.addSubjectScore("Total", 72, 8, 0);
        MockExamResult tyt2 = new MockExamResult("EX-2", ExamType.TYT, LocalDate.of(2026, 12, 15));
        tyt2.addSubjectScore("Total", 82, 8, 0);
        MockExamResult ayt1 = new MockExamResult("EX-3", ExamType.AYT, LocalDate.of(2026, 12, 16));
        ayt1.addSubjectScore("Total", 52, 8, 0);

        student.addMockExam(tyt1);
        student.addMockExam(tyt2);
        student.addMockExam(ayt1);

        assertEquals(75.0, student.getAverageNetByExamType(ExamType.TYT), 0.001);
        assertEquals("EX-2", student.getLatestMockExam(ExamType.TYT).getExamId());
        assertEquals(50.0, student.getAverageNetByExamType(ExamType.AYT), 0.001);
        assertEquals(0.0, student.getAverageNetByExamType(ExamType.YDT), 0.001);
    }

    @Test
    @DisplayName("Delegates track filtering to the student's TopicBacklog")
    void shouldDelegateTrackFilteringToBacklog() {
        TopicBacklog backlog = new TopicBacklog("BKL-1");
        backlog.addTopic(new Topic("T-1", "Paragraph", "Turkish", ExamType.TYT));
        backlog.addTopic(new Topic("T-2", "Vectors", "Physics", ExamType.AYT));
        backlog.addTopic(new Topic("T-3", "Poetry", "Literature", ExamType.AYT));

        Student student = new Student("231805059", "Furkan Akca", ExamTrack.NUMERIC, backlog, new StudySchedule("SCH-1"));
        List<String> ids = student.getAvailableTopicsForTrack().stream().map(Topic::getTopicId).toList();

        assertEquals(2, ids.size());
        assertTrue(ids.containsAll(List.of("T-1", "T-2")));
    }
}