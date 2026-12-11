package com.ziad.pay.services;

import com.ziad.pay.DAOs.request.NotificationRequestDAO;
import com.ziad.pay.DAOs.risponse.NotificationRisponseDAO;
import com.ziad.pay.executer.DatabaseRun;

import java.util.ArrayList;
import java.util.List;

public class NotificationServices {
    private  List<NotificationRisponseDAO> notifications ;
    // 1. إنشاء وتخزين نوتيفيكيشن جديدة
    public boolean createNotification(String title, String message) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Notification title cannot be empty.");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Notification message cannot be empty.");
        }

        NotificationRequestDAO notification = new NotificationRequestDAO();
        notification.setTitle(title.trim());
        notification.setMsg(message.trim());
        notification.setSeen(false);
        DatabaseRun.insertNotification(notification);
        return true;
    }

    // 2. عرض الرسائل (العنوان + وصف ملخص + Alert)
    public List<String> getSummaryAlerts(int userId, int page) {
        final int pageSize = 5;
        if (page < 1) {
            throw new IllegalArgumentException("Page number must be 1 or greater.");
        }

        List<String> summaries = new ArrayList<>();
        notifications = DatabaseRun.notificatonfindBy(1, userId);

        if (notifications == null || notifications.isEmpty()) {
            return summaries;
        }

        int startIndex = (page - 1) * pageSize;
        if (startIndex >= notifications.size()) {
            return summaries; 
        }

        int endIndex = Math.min(startIndex + pageSize, notifications.size());

        for (int i = startIndex; i < endIndex; i++) {
            Notification n = notifications.get(i);
            String alert = n.isSeen() ? "[SEEN]" : "[ALERT - NEW]";
            String shortDesc = summarize(n.getMsg(), 45);
            summaries.add(
                alert + " #" + n.getId() + " | " + n.getTitle() + " - " + shortDesc
            );
        }

        return summaries;
    }
    // 3. عرض تفاصيل رسالة واحدة بدقة
    public String getDetails(int notificationId) {
        Notification n = DatabaseRun.getNotificationById(notificationId);
        if (n == null) {
            throw new IllegalArgumentException("Notification not found with id: " + notificationId);
        }
        markAsSeen(notificationId) ;
        return "ID: " + n.getId() + "\n"
             + "Title: " + n.getTitle() + "\n"
             + "Message: " + n.getMsg() + "\n";         
    }
    // 4. عمل Seen لرسالة واحدة فقط عند فتحها
    public boolean markAsSeen(int notificationId) {
        Notification n = DatabaseRun.getNotificationById(notificationId);
        if (n == null) {
            throw new IllegalArgumentException("Notification not found with id: " + notificationId);
        }
        if (!n.isSeen()) {
            n.setSeen(true);
            DatabaseRun.notificationUpdateBy(notificationId, 2, n.isSeen());
            return true;
        }
        return false;
    }
    private String summarize(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength).trim() + "...";
    }
}