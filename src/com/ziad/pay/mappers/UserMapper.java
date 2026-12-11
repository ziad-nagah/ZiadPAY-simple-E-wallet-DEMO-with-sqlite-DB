package com.ziad.pay.mappers;

import com.ziad.pay.DAOs.UserNamePasswdDAO;
import com.ziad.pay.DAOs.UserPhoneNameDAO;
import com.ziad.pay.DAOs.request.UserRequestDAO;
import com.ziad.pay.DAOs.risponse.UserRisponseDAO;
import com.ziad.pay.model.User;

public interface UserMapper {
	UserPhoneNameDAO userToUserPoneNameDAO(User user);
	UserRisponseDAO userToUserRisponseDAO(User user);
	UserNamePasswdDAO userToUserNamePasswdDAO(User user);
	UserRequestDAO userToUserRequestDAO(User user);

}
