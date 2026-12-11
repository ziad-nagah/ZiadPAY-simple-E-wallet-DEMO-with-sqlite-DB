package com.ziad.pay.DAOs.risponse;

public class WalletRisponseDAO {
	    private int id;
	    private String walletName;
	    private int user;
	    private double balance;

	    public WalletRisponseDAO() {
	    }

	    public WalletRisponseDAO(int id, String walletName, int user, double balance) {
	        this.id = id;
	        this.walletName = walletName;
	        this.user = user;
	        this.balance = balance;
	    }

	    public int getId() {
	        return id;
	    }

	    public void setId(int id) {
	        this.id = id;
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
