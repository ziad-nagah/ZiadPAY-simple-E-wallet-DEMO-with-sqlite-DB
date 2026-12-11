package com.ziad.pay.mappers.impl;

import com.ziad.pay.DAOs.UserNamePasswdDAO;
import com.ziad.pay.DAOs.UserPhoneNameDAO;
import com.ziad.pay.DAOs.request.UserRequestDAO;
import com.ziad.pay.DAOs.risponse.UserRisponseDAO;
import com.ziad.pay.mappers.UserMapper;
import com.ziad.pay.model.User;

public class UserMapperImpl implements UserMapper{



	@Override
	public UserPhoneNameDAO userToUserPoneNameDAO(User user) {
		return new UserPhoneNameDAO(user.getName(),user.getPhone());
	}

	@Override
	public UserRisponseDAO userToUserRisponseDAO(User user) {
		return new UserRisponseDAO(user.getId(),user.getName(),user.getPhone(),user.getPasswd());
	}

	@Override
	public UserNamePasswdDAO userToUserNamePasswdDAO(User user) {
		return new UserNamePasswdDAO(user.getName(),user.getPasswd());
	}

	@Override
	public UserRequestDAO userToUserRequestDAO(User user) {
		return new UserRequestDAO(user.getName(),user.getPhone(),user.getPasswd()) ;
	}

	
}
