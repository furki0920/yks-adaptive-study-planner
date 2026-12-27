/*
 * Name(s) Surname(s) : Furkan AKCA, Mert YILMAZKARA, Eralp IZCI
 * Student No(s)#     : 231805059, 231805053, 231805040
 * General Comments   : GoF Observer interface receiving study schedule and block lifecycle events.
 */
package com.adu.yksplanner.observer;

import com.adu.yksplanner.model.NotificationMode;
import com.adu.yksplanner.model.StudyBlock;

public interface StudyEventObserver {
    void onBlockOverdue(StudyBlock block, NotificationMode mode);
    void onBlockCompleted(StudyBlock block, NotificationMode mode);
    void onScheduleChanged(String message, NotificationMode mode);
}