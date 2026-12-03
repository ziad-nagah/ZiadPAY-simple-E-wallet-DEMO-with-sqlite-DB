package com.ziad.pay.services;

import com.ziad.pay.executer.DatabaseRun;
import com.ziad.pay.model.User;
import com.ziad.pay.model.Wallet;

public class UserService {
    private final User user;
    private final Wallet wallet;
    

    public UserService(User user, Wallet wallet) {
        this.user = user;
        this.wallet = wallet;
    }
  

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
//------------------------------------------------
    public void linkWallet(int userId, String walletName, double initialBalance) {
        if (walletName == null || walletName.isBlank() || initialBalance < 0) {
            System.err.println("Invalid wallet name or negative balance.");
        }

        User user = DatabaseRun.userfindBy(0,userId);
        if (user == null) {
            System.err.println("Cannot link wallet: User not found with id: " + userId);
        }
        

        Wallet wallet = new Wallet(walletName.trim(), userId, initialBalance);
        //wallet add
    }
}
