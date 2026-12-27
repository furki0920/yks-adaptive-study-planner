/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : Manages scheduled StudyBlocks with overlap validation (BR-03), overdue checks (BR-04), and template application (UC-03).
 */
package com.adu.yksplanner.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class StudySchedule {

    private final String scheduleId;
    private final List<StudyBlock> blocks;
    private int dailyCapacityMinutes;

    public StudySchedule(String scheduleId) {
        this(scheduleId, 480);
    }

    public StudySchedule(String scheduleId, int dailyCapacityMinutes) {
        if (dailyCapacityMinutes <= 0) {
            throw new IllegalArgumentException("Daily capacity must be greater than zero.");
        }
        this.scheduleId = scheduleId;
        this.dailyCapacityMinutes = dailyCapacityMinutes;
        this.blocks = new ArrayList<>();
    }

    public void addBlock(StudyBlock block) {
        if (block == null) {
            throw new IllegalArgumentException("Study block must not be null.");
        }
        if (hasOverlap(block.getScheduledDate(), block.getStartTime(), block.getDurationInMinutes())) {
            throw new IllegalStateException("Study block overlaps with an existing scheduled block.");
        }
        blocks.add(block);
    }

    public boolean hasOverlap(LocalDate date, LocalTime startTime, int durationMinutes) {
        return hasOverlapExcluding(null, date, startTime, durationMinutes);
    }

    public boolean hasOverlapExcluding(String excludeBlockId, LocalDate date, LocalTime startTime, int durationMinutes) {
        for (StudyBlock existing : blocks) {
            if (excludeBlockId != null && excludeBlockId.equals(existing.getBlockId())) {
                continue;
            }
            if (existing.overlapsWith(date, startTime, durationMinutes)) {
                return true;
            }
        }
        return false;
    }

    public boolean removeBlockById(String blockId) {
        if (blockId == null) {
            return false;
        }
        return blocks.removeIf(block -> blockId.equals(block.getBlockId()));
    }

    public StudyBlock findBlockById(String blockId) {
        if (blockId == null) {
            return null;
        }
        for (StudyBlock block : blocks) {
            if (blockId.equals(block.getBlockId())) {
                return block;
            }
        }
        return null;
    }

    public void rescheduleBlock(String blockId, LocalDate newDate, LocalTime newTime) {
        StudyBlock block = findBlockById(blockId);
        if (block == null) {
            throw new IllegalArgumentException("Study block not found: " + blockId);
        }
        if (hasOverlapExcluding(blockId, newDate, newTime, block.getDurationInMinutes())) {
            throw new IllegalStateException("Target time slot overlaps with an existing study block.");
        }
        block.rescheduleTo(newDate, newTime);
    }

    public List<StudyBlock> checkAndFlagOverdueBlocks(LocalDateTime now) {
        List<StudyBlock> newlyOverdue = new ArrayList<>();
        for (StudyBlock block : blocks) {
            if (block.checkAndFlagOverdue(now)) {
                newlyOverdue.add(block);
            }
        }
        return newlyOverdue;
    }

    public List<StudyBlock> getOverdueBlocks() {
        List<StudyBlock> overdue = new ArrayList<>();
        for (StudyBlock block : blocks) {
            if (block.getExecutionStatus() == ExecutionStatus.OVERDUE) {
                overdue.add(block);
            }
        }
        return overdue;
    }

    public List<StudyBlock> getBlocksForDate(LocalDate date) {
        List<StudyBlock> result = new ArrayList<>();
        if (date == null) {
            return result;
        }
        for (StudyBlock block : blocks) {
            if (date.equals(block.getScheduledDate())) {
                result.add(block);
            }
        }
        result.sort(Comparator.comparing(StudyBlock::getStartTime));
        return result;
    }

    public int applyTemplate(ScheduleTemplate template, LocalDate weekStartDate, OverlapResolutionMode mode) {
        if (template == null || weekStartDate == null || mode == null) {
            throw new IllegalArgumentException("Template, week start date, and resolution mode must not be null.");
        }
        String prefix = template.getTemplateId() + "-" + weekStartDate;
        List<StudyBlock> candidates = template.instantiateForWeek(weekStartDate, prefix);
        int addedCount = 0;

        for (StudyBlock candidate : candidates) {
            boolean overlaps = hasOverlap(candidate.getScheduledDate(), candidate.getStartTime(), candidate.getDurationInMinutes());
            if (!overlaps) {
                blocks.add(candidate);
                addedCount++;
                continue;
            }
            if (mode == OverlapResolutionMode.MERGE) {
                continue;
            }
            boolean blockedByCompleted = false;
            for (StudyBlock existing : blocks) {
                if (existing.overlapsWith(candidate.getScheduledDate(), candidate.getStartTime(), candidate.getDurationInMinutes())
                        && existing.getExecutionStatus() == ExecutionStatus.COMPLETED) {
                    blockedByCompleted = true;
                    break;
                }
            }
            if (blockedByCompleted) {
                continue;
            }
            Iterator<StudyBlock> iterator = blocks.iterator();
            while (iterator.hasNext()) {
                StudyBlock existing = iterator.next();
                if (existing.overlapsWith(candidate.getScheduledDate(), candidate.getStartTime(), candidate.getDurationInMinutes())) {
                    iterator.remove();
                }
            }
            blocks.add(candidate);
            addedCount++;
        }
        return addedCount;
    }

    public int getTotalMinutesForDate(LocalDate date) {
        int total = 0;
        for (StudyBlock block : getBlocksForDate(date)) {
            total += block.getDurationInMinutes();
        }
        return total;
    }

    public int getTotalCompletedMinutes() {
        int total = 0;
        for (StudyBlock block : blocks) {
            if (block.getExecutionStatus() == ExecutionStatus.COMPLETED) {
                total += block.getDurationInMinutes();
            }
        }
        return total;
    }

    public double getCompletionPercentage() {
        if (blocks.isEmpty()) {
            return 0.0;
        }
        long completed = blocks.stream()
                .filter(b -> b.getExecutionStatus() == ExecutionStatus.COMPLETED)
                .count();
        return (completed * 100.0) / blocks.size();
    }

    public String getScheduleId() {
        return scheduleId;
    }

    public int getDailyCapacityMinutes() {
        return dailyCapacityMinutes;
    }

    public void setDailyCapacityMinutes(int dailyCapacityMinutes) {
        if (dailyCapacityMinutes <= 0) {
            throw new IllegalArgumentException("Daily capacity must be greater than zero.");
        }
        this.dailyCapacityMinutes = dailyCapacityMinutes;
    }

    public List<StudyBlock> getBlocks() {
        return Collections.unmodifiableList(blocks);
    }
}