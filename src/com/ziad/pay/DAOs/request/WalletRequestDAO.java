package com.ziad.pay.DAOs.request;

public class WalletRequestDAO {
	    private String walletName;
	    private int user;
	    private double balance;

	    public WalletRequestDAO() {
	    }

	    public WalletRequestDAO(String walletName, int user, double balance) {
	        this.walletName = walletName;
	        this.user = user;
	        this.balance = balance;
	    }

	    public String getWalletName() {
	        return walletName;
	    }

	    public void setWalletName(String walletName) {
	        this.walletName = walletName;
	    }

	    public int getUser() {
	        return user;
	    }

	    public void setUser(int user) {
	        this.user = user;
	    }

	    public double getBalance() {
	        return balance;
	    }

	    public void setBalance(double balance) {
	        this.balance = balance;
	    }

}
