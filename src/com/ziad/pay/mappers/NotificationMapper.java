package com.ziad.pay.mappers;

import com.ziad.pay.DAOs.NotificationDAO;
import com.ziad.pay.DAOs.request.NotificationRequestDAO;
import com.ziad.pay.model.Notification;

public interface NotificationMapper {
	NotificationDAO notificationToNotificationRisponseDAO(Notification notification);
	NotificationRequestDAO notificationToNotificationRequestDAO(Notification notification);

}
