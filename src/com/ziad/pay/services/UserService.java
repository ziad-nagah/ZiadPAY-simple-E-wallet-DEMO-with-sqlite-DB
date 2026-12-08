package com.ziad.pay.services;

import com.ziad.pay.executer.DatabaseRun;
import com.ziad.pay.model.User;

public class UserService {
    private  User user;
    
    public UserService() {
    }
    public UserService(User user) {
        this.user = user;
    }
  

    //------------------------------------------
    public User signUp(String username, String phone, String password) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone cannot be empty.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }

        String cleanUsername = username.trim();
        String cleanPhone = phone.trim();

        User existingByName = DatabaseRun.userfindBy(1, cleanUsername);
        if (existingByName != null && existingByName.getName() != null
                && existingByName.getName().equalsIgnoreCase(cleanUsername)) {
            throw new IllegalStateException("Username is already taken: " + cleanUsername);
        }

        User existingByPhone = DatabaseRun.userfindBy(2, cleanPhone); // تأكد من رقم الـ index الخاص بالتليفون في userfindBy
        if (existingByPhone != null && existingByPhone.getPhone() != null
                && existingByPhone.getPhone().equalsIgnoreCase(cleanPhone)) {
            throw new IllegalStateException("Phone is already registered: " + cleanPhone);
        }

        User user = new User();
        user.setName(cleanUsername);
        user.setPhone(cleanPhone);
        user.setPasswd(password);

        DatabaseRun.insertUser(user);
        return user;
    }
    //------------------------------------------
    public User login(String name, String passwd) {
        if (name == null || name.isBlank() || passwd == null || passwd.isBlank()) {
            System.err.println("name and password are required.");
            return null;
        }
			User dao= DatabaseRun.userfindBy(1,name);	 
			  if (dao != null && dao.getPasswd().equals(passwd)) {
		            System.out.println("Logged in successfully: " + user.getName());
		            return user;
		        }

      

        System.err.println("Invalid phone or password.");
        return null;
    }
//-------------------------------------------
    public boolean updateAccount(int userId, String newName, String newPhone) {
        if (newName == null || newName.isBlank() || newPhone == null || newPhone.isBlank()) {
            System.err.println("Name and phone cannot be empty.");
            return false;
        }

        User existingUser = DatabaseRun.userfindBy(0,userId);
        if (existingUser == null) {
            System.err.println("User not found with id: " + userId);
            return false;
        }

        existingUser.setName(newName.trim());
        existingUser.setPhone(newPhone.trim());

        boolean updated = DatabaseRun.userupdateBy(userId,1,existingUser.getName()) &&
        		          DatabaseRun.userupdateBy(userId,1,existingUser.getPhone());
        if (updated) {
            System.out.println("Account updated successfully.");
            
        }
        return updated;
    }
//---------------------------------------------
    public boolean deleteAccount(int userId) {
        User existingUser = DatabaseRun.userfindBy(0,userId);
        if (existingUser == null) {
            System.err.println("User not found with id: " + userId);
            return false;
        }

        boolean deleted = DatabaseRun.deleteًUserByUserId(userId);
        if (deleted) {
            System.out.println("Account deleted successfully.");
        }
        return deleted;
    }
 
    }

