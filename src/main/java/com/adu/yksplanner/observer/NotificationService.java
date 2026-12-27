/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : Concrete observer formatting or suppressing study alerts according to NotificationMode.
 */
package com.adu.yksplanner.observer;

import com.adu.yksplanner.model.NotificationMode;
import com.adu.yksplanner.model.StudyBlock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NotificationService implements StudyEventObserver {

    private final List<String> notifications;

    public NotificationService() {
        this.notifications = new ArrayList<>();
    }

    @Override
    public void onBlockOverdue(StudyBlock block, NotificationMode mode) {
        if (block == null || mode == null || mode == NotificationMode.SILENT) {
            return;
        }
        String topicName = block.getCoveredTopic() != null ? block.getCoveredTopic().getTopicName() : "Study Block";
        if (mode == NotificationMode.STRICT) {
            notifications.add("[STRICT] OVERDUE: " + block.getBlockId() + " (" + topicName + ") missed on "
                    + block.getScheduledDate() + ". Smart recovery recommended.");
        } else {
            notifications.add("[FLEXIBLE] Reminder: " + block.getBlockId() + " (" + topicName
                    + ") is overdue and can be rescheduled.");
        }
    }

    @Override
    public void onBlockCompleted(StudyBlock block, NotificationMode mode) {
        if (block == null || mode == null || mode == NotificationMode.SILENT) {
            return;
        }
        notifications.add("[" + mode.name() + "] COMPLETED: " + block.getBlockId() + " finished successfully.");
    }

    @Override
    public void onScheduleChanged(String message, NotificationMode mode) {
        if (message == null || message.isBlank() || mode == null || mode == NotificationMode.SILENT) {
            return;
        }
        notifications.add("[" + mode.name() + "] SCHEDULE: " + message);
    }

    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    public int getNotificationCount() {
        return notifications.size();
    }

    public void clearNotifications() {
        notifications.clear();
    }
}