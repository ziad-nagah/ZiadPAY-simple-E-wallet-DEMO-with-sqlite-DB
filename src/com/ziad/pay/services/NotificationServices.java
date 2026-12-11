package com.ziad.pay.services;

import com.ziad.pay.DAOs.NotificationTypeTitleMsgDAO;
import com.ziad.pay.DAOs.request.NotificationRequestDAO;
import com.ziad.pay.DAOs.risponse.NotificationRisponseDAO;
import com.ziad.pay.DAOs.risponse.UserRisponseDAO;
import com.ziad.pay.executer.DatabaseRun;
import com.ziad.pay.mappers.NotificationMapper;

import java.util.ArrayList;
import java.util.List;

public class NotificationServices {
    private  List<NotificationRisponseDAO> notifications ;
	private UserRisponseDAO user;
	private NotificationMapper notificationMapper;
    public NotificationServices(UserRisponseDAO user ) {
    	this.user = user;
	}

	// 1. إنشاء وتخزين نوتيفيكيشن جديدة
    public boolean createNotification(NotificationTypeTitleMsgDAO notification) {
        if (notification.getTitle() == null || notification.getTitle().isBlank()) {
            throw new IllegalArgumentException("Notification title cannot be empty.");
        }
        if (notification.getMsg() == null || notification.getMsg().isBlank()) {
            throw new IllegalArgumentException("Notification message cannot be empty.");
        }

        NotificationRequestDAO notifi = new NotificationRequestDAO();
        notifi.setType(notification.getType().trim());
        notifi.setTitle(notification.getTitle().trim());
        notifi.setMsg(notification.getMsg().trim());
        notifi.setUser(user.getId());
        notifi.setSeen(false);
        DatabaseRun.insertNotification(notifi);
        return true;
    }

    // 2. عرض الرسائل (العنوان + وصف ملخص + Alert)
    public List<String> getSummaryAlerts( int page) {
        final int pageSize = 5;
        if (page < 1) {
            throw new IllegalArgumentException("Page number must be 1 or greater.");
        }

        List<String> summaries = new ArrayList<>();
        notifications = DatabaseRun.notificatonfindBy(1, user.getId());
        if (notifications == null || notifications.isEmpty()) {
            return summaries;
        }

        int startIndex = (page - 1) * pageSize;
        if (startIndex >= notifications.size()) {
            return summaries; 
        }

        int endIndex = Math.min(startIndex + pageSize, notifications.size());

        for (int i = startIndex; i < endIndex; i++) {
            NotificationRisponseDAO n = notifications.get(i);
            String alert = n.isSeen() ? "[SEEN]" : "[ALERT - NEW]";
            String shortDesc = summarize(n.getMsg(), 45);
            summaries.add(
                alert + " #" + n.getId() + " | " + n.getTitle() + " - " + shortDesc
            );
        }

        return summaries;
    }
    // 3. عرض تفاصيل رسالة واحدة بدقة
    public String getDetails(NotificationRisponseDAO notification) {
         notification =notificationMapper.notificationToNotificationRisponseDAO( DatabaseRun.getNotificationById(notification.getId()));
        if (notification == null) {
            throw new IllegalArgumentException("Notification not found with " );
        }
        markAsSeen(notification.getId()) ;
        return "ID: " + notification.getId() + "\n"
             + "Title: " + notification.getTitle() + "\n"
             + "Message: " + notification.getMsg() + "\n";         
    }
    // 4. عمل Seen لرسالة واحدة فقط عند فتحها
    public boolean markAsSeen(int notificationId) {
        NotificationRisponseDAO n = notificationMapper.notificationToNotificationRisponseDAO(DatabaseRun.getNotificationById(notificationId));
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