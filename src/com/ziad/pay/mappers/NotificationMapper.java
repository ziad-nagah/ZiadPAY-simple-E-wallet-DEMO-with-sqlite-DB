package com.ziad.pay.mappers;

import com.ziad.pay.DAOs.request.NotificationRequestDAO;
import com.ziad.pay.DAOs.risponse.NotificationRisponseDAO;
import com.ziad.pay.model.Notification;

public interface NotificationMapper {
	NotificationRisponseDAO notificationToNotificationRisponseDAO(Notification notification);
	NotificationRequestDAO notificationToNotificationRequestDAO(Notification notification);

}
