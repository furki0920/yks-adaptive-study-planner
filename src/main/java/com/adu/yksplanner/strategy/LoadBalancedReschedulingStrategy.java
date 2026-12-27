/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : Distributes overdue StudyBlocks across the least-loaded upcoming days inside a planning horizon.
 */
package com.adu.yksplanner.strategy;

import com.adu.yksplanner.model.ExecutionStatus;
import com.adu.yksplanner.model.StudyBlock;
import com.adu.yksplanner.model.StudySchedule;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class LoadBalancedReschedulingStrategy implements ReschedulingStrategy {

    private final int horizonDays;
    private final LocalTime dayStart;
    private final LocalTime dayEnd;
    private final int stepMinutes;

    public LoadBalancedReschedulingStrategy() {
        this(7, LocalTime.of(8, 0), LocalTime.of(22, 0), 30);
    }

    public LoadBalancedReschedulingStrategy(int horizonDays, LocalTime dayStart, LocalTime dayEnd, int stepMinutes) {
        if (horizonDays <= 0 || dayStart == null || dayEnd == null || !dayEnd.isAfter(dayStart) || stepMinutes <= 0) {
            throw new IllegalArgumentException("Invalid horizon, daily window, or step minutes.");
        }
        this.horizonDays = horizonDays;
        this.dayStart = dayStart;
        this.dayEnd = dayEnd;
        this.stepMinutes = stepMinutes;
    }

    @Override
    public int rescheduleOverdueBlocks(StudySchedule schedule, List<StudyBlock> overdueBlocks, LocalDate startDate) {
        if (schedule == null || overdueBlocks == null || startDate == null) {
            throw new IllegalArgumentException("Schedule, overdue blocks, and start date must not be null.");
        }
        int rescheduledCount = 0;

        for (StudyBlock block : overdueBlocks) {
            if (block == null || block.getExecutionStatus() != ExecutionStatus.OVERDUE) {
                continue;
            }
            if (schedule.findBlockById(block.getBlockId()) == null) {
                continue;
            }
            int duration = block.getDurationInMinutes();
            LocalDate bestDate = null;
            LocalTime bestSlot = null;
            int bestLoad = Integer.MAX_VALUE;

            for (int dayOffset = 0; dayOffset < horizonDays; dayOffset++) {
                LocalDate candidateDate = startDate.plusDays(dayOffset);
                int effectiveMinutes = schedule.getTotalMinutesForDate(candidateDate);
                if (candidateDate.equals(block.getScheduledDate())) {
                    effectiveMinutes -= duration;
                }
                if (effectiveMinutes + duration > schedule.getDailyCapacityMinutes()) {
                    continue;
                }
                LocalTime freeSlot = findFirstFreeSlot(schedule, block.getBlockId(), candidateDate, duration);
                if (freeSlot != null && effectiveMinutes < bestLoad) {
                    bestLoad = effectiveMinutes;
                    bestDate = candidateDate;
                    bestSlot = freeSlot;
                }
            }

            if (bestDate != null && bestSlot != null) {
                schedule.rescheduleBlock(block.getBlockId(), bestDate, bestSlot);
                rescheduledCount++;
            }
        }
        return rescheduledCount;
    }

    private LocalTime findFirstFreeSlot(StudySchedule schedule, String blockId, LocalDate date, int duration) {
        int startMin = dayStart.getHour() * 60 + dayStart.getMinute();
        int endMin = dayEnd.getHour() * 60 + dayEnd.getMinute();
        for (int minute = startMin; minute + duration <= endMin; minute += stepMinutes) {
            LocalTime candidateTime = LocalTime.of(minute / 60, minute % 60);
            if (!schedule.hasOverlapExcluding(blockId, date, candidateTime, duration)) {
                return candidateTime;
            }
        }
        return null;
    }
}