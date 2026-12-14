package com.ziad.pay.mappers.impl;

import com.ziad.pay.DAOs.NotificationDAO;
import com.ziad.pay.DAOs.request.NotificationRequestDAO;
import com.ziad.pay.mappers.NotificationMapper;
import com.ziad.pay.model.Notification;

public class NotificationMapperImpl implements NotificationMapper{

	@Override
	public NotificationDAO notificationToNotificationRisponseDAO(Notification notification) {
		
		return new NotificationDAO(notification.getId(),notification.getType(),notification.getUser(),notification.getMsg(),notification.getTitle(),notification.isSeen()) ;
	}

	@Override
	public NotificationRequestDAO notificationToNotificationRequestDAO(Notification notification) {
		
		return new NotificationRequestDAO(notification.getType(),notification.getUser(),notification.getMsg(),notification.getTitle(),notification.isSeen());
	}
	

}
