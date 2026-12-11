package com.ziad.pay.mappers.impl;

import com.ziad.pay.DAOs.request.NotificationRequestDAO;
import com.ziad.pay.DAOs.risponse.NotificationRisponseDAO;
import com.ziad.pay.mappers.NotificationMapper;
import com.ziad.pay.model.Notification;

public class NotificationMapperImpl implements NotificationMapper{

	@Override
	public NotificationRisponseDAO notificationToNotificationRisponseDAO(Notification notification) {
		
		return new NotificationRisponseDAO(notification.getId(),notification.getType(),notification.getUser(),notification.getMsg(),notification.getTitle(),notification.isSeen()) ;
	}

	@Override
	public NotificationRequestDAO notificationToNotificationRequestDAO(Notification notification) {
		
		return new NotificationRequestDAO(notification.getType(),notification.getUser(),notification.getMsg(),notification.getTitle(),notification.isSeen());
	}
	

}
