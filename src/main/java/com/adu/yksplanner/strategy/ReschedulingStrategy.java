/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : GoF Strategy interface for Smart Recovery rescheduling of overdue StudyBlocks (UC-04).
 */
package com.adu.yksplanner.strategy;

import com.adu.yksplanner.model.StudyBlock;
import com.adu.yksplanner.model.StudySchedule;

import java.time.LocalDate;
import java.util.List;

public interface ReschedulingStrategy {
    int rescheduleOverdueBlocks(StudySchedule schedule, List<StudyBlock> overdueBlocks, LocalDate startDate);
}