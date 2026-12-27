/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : Reusable weekly study template that generates StudyBlock instances (UC-03).
 */
package com.adu.yksplanner.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScheduleTemplate {

    private final String templateId;
    private final String templateName;
    private final ExamTrack targetTrack;
    private final List<TemplateSlot> slots;

    public ScheduleTemplate(String templateId, String templateName, ExamTrack targetTrack) {
        this.templateId = templateId;
        this.templateName = templateName;
        this.targetTrack = targetTrack;
        this.slots = new ArrayList<>();
    }

    public void addSlot(TemplateSlot slot) {
        if (slot != null) {
            slots.add(slot);
        }
    }

    public List<StudyBlock> instantiateForWeek(LocalDate weekStartDate, String idPrefix) {
        if (weekStartDate == null) {
            throw new IllegalArgumentException("Week start date must not be null.");
        }
        String prefix = (idPrefix == null || idPrefix.isBlank()) ? templateId : idPrefix;
        List<StudyBlock> generated = new ArrayList<>();
        int index = 1;
        for (TemplateSlot slot : slots) {
            int dayOffset = (slot.getDayOfWeek().getValue() - weekStartDate.getDayOfWeek().getValue() + 7) % 7;
            LocalDate blockDate = weekStartDate.plusDays(dayOffset);
            String blockId = prefix + "-B" + index++;
            generated.add(new StudyBlock(blockId, blockDate, slot.getStartTime(), slot.getDurationInMinutes(), slot.getTopic()));
        }
        return generated;
    }

    public String getTemplateId() {
        return templateId;
    }

    public String getTemplateName() {
        return templateName;
    }

    public ExamTrack getTargetTrack() {
        return targetTrack;
    }

    public List<TemplateSlot> getSlots() {
        return Collections.unmodifiableList(slots);
    }
}