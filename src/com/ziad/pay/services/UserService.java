package com.ziad.pay.services;

import com.ziad.pay.executer.DatabaseRun;
import com.ziad.pay.mappers.UserMapper;
import com.ziad.pay.DAOs.UserPhoneNameDAO;
import com.ziad.pay.DAOs.UserNamePasswdDAO;
import com.ziad.pay.DAOs.request.UserRequestDAO;
import com.ziad.pay.DAOs.risponse.UserRisponseDAO;
public class UserService {
    private  UserRequestDAO user;
    UserMapper userMapper ;
    public UserService() {
    }
    //------------------------------------------
    public boolean signUp() { 
        if (user.getName() == null || user.getName().isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (user.getPhone() == null || user.getPhone().isBlank()) {
            throw new IllegalArgumentException("Phone cannot be empty.");
        }
        if (user.getPasswd() == null || user.getPasswd().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }

        String cleanUsername = user.getName().trim();
        String cleanPhone = user.getPhone().trim();

        UserPhoneNameDAO exist = userMapper.userToUserPoneNameDAO(DatabaseRun.userfindBy(1, cleanUsername));
        if (exist != null && exist.getName() != null
                && exist.getName().equalsIgnoreCase(cleanUsername)) {
            throw new IllegalStateException("Username is already taken: " + cleanUsername);
        }

         exist = userMapper.userToUserPoneNameDAO(DatabaseRun.userfindBy(2, cleanPhone)); // تأكد من رقم الـ index الخاص بالتليفون في userfindBy
        if (exist != null && exist.getPhone() != null
                && exist.getPhone().equalsIgnoreCase(cleanPhone)) {
            throw new IllegalStateException("Phone is already registered: " + cleanPhone);
        }

        UserRequestDAO userdao = new UserRequestDAO();
        userdao.setName(cleanUsername);
        userdao.setPhone(cleanPhone);
        userdao.setPasswd(user.getPasswd());

        DatabaseRun.insertUser(userdao);
        return true;
    }
    //------------------------------------------
    public boolean login() {
        if (user.getName() == null || user.getName().isBlank() || user.getPasswd() == null || user.getPasswd().isBlank()) {
            System.err.println("name and password are required.");
            return false;
        }
			UserNamePasswdDAO dao= userMapper.userToUserNamePasswdDAO(DatabaseRun.userfindBy(1,user.getName())) ;	 
			  if (dao != null && dao.getPasswd().equals(user.getPasswd())) {
		            System.out.println("Logged in successfully: " + user.getName());
		            return true;
		        }
        System.err.println("Invalid phone or password.");
        return false;
    }
//-------------------------------------------
    public boolean updateAccount( String newName, String newPhone,String newPasswd) {
    	boolean updated;
        if (newName == null || newName.isBlank() || newPhone == null || newPhone.isBlank()) {
            System.err.println("Name and phone cannot be empty.");
            return false;
        }

        UserRisponseDAO exist = userMapper.userToUserRisponseDAO(DatabaseRun.userfindBy(1,user.getName()));
        if (exist == null) {
            System.err.println("User not found with id: " + user.getName());
            return false;
        }

        exist.setName(newName.trim());
        exist.setPhone(newPhone.trim());
        
        if(newPasswd == null) 
        	updated = DatabaseRun.userupdateBy(exist.getId(),0,exist.getName()) &&
	          DatabaseRun.userupdateBy(exist.getId(),1,exist.getPhone());
        	
        exist.setPasswd(newPasswd);
          updated = DatabaseRun.userupdateBy(exist.getId(),0,exist.getName()) &&
    	          DatabaseRun.userupdateBy(exist.getId(),1,exist.getPhone()) &&
    	          DatabaseRun.userupdateBy(exist.getId(),2,exist.getPasswd());
        if (updated) {
            System.out.println("Account updated successfully.");     
        }else {System.err.print("one of youe data is repeated use new one");}
        return updated;
    }
//---------------------------------------------
    public boolean deleteAccount() {
        UserRisponseDAO exist =userMapper.userToUserRisponseDAO(DatabaseRun.userfindBy(1,user.getName()));
        if (exist == null) {
            System.err.println("User not found with id: " + user.getName());
            return false;
        }

        boolean deleted = DatabaseRun.deleteًUserByUserId(exist.getId());
        if (deleted) {
            System.out.println("Account deleted successfully.");
        }
        return deleted;
    }
 
    }

