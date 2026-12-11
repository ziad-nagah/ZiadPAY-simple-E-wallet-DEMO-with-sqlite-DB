package com.ziad.pay.services;

import com.ziad.pay.DAOs.request.UserRequestDAO;
import com.ziad.pay.DAOs.request.WalletRequestDAO;
import com.ziad.pay.DAOs.risponse.UserRisponseDAO;
import com.ziad.pay.DAOs.risponse.WalletRisponseDAO;
import com.ziad.pay.executer.DatabaseRun;
import com.ziad.pay.mappers.UserMapper;
import com.ziad.pay.mappers.WalletMapper;

public class WalletServices {
    private final UserRequestDAO user;
    private final WalletRequestDAO wallet;
    private WalletMapper walletMapper;
    private UserMapper userMapper;
    // IoC via Constructor Injection
    public WalletServices(UserRequestDAO user, WalletRequestDAO wallet) {
        this.user = user;
        this.wallet = wallet;
    }

    // إنشاء محفظة جديدة وربطها بالمستخدم الحالي
    public boolean createWallet() {
        if (this.user == null) {
            throw new IllegalStateException("Connect a user first before creating a wallet.");
        }
        if (wallet.getWalletName() == null || wallet.getWalletName().isBlank()) {
            throw new IllegalArgumentException("Wallet name cannot be empty.");
        }
       
       
        DatabaseRun.insertWallet(wallet);
        return true;
    }
    // دالة خفيفة لربط حساب المستخدم بالمحفظة
    public void connectToUser() {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }
        if (wallet == null) {
            throw new IllegalArgumentException("Wallet cannot be null.");
        }
        UserRisponseDAO userdao = userMapper.userToUserRisponseDAO(DatabaseRun.userfindBy(1, user.getName())) ;
        WalletRisponseDAO walletdao = walletMapper.WalletToWalletRisponseDAO(DatabaseRun.walletfindBy(1, userdao.getId())) ;
        walletdao.setId(DatabaseRun.walletfindBy(1, userdao.getId()).getId()); 
        walletdao.setUser(userdao.getId());
        DatabaseRun.walletupdateBy(walletdao.getId(), 1, wallet.getUser());
    }

    // إيداع مبلغ
    public void deposit(double amount) {
        if (this.wallet == null) {
            throw new IllegalStateException("No wallet connected.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }

        this.wallet.setBalance(this.wallet.getBalance() + amount);
        int walletId = DatabaseRun.walletfindBy(1, wallet.getWalletName()).getId();
        DatabaseRun.walletupdateBy(walletId, 2,wallet.getBalance());
    }

    // سحب مبلغ
    public void withdraw(double amount) {
        if (this.wallet == null) {
            throw new IllegalStateException("No wallet connected.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }
        if (this.wallet.getBalance() < amount) {
            throw new IllegalStateException("Insufficient balance.");
        }

        this.wallet.setBalance(this.wallet.getBalance() - amount);
        int walletId = DatabaseRun.walletfindBy(1, wallet.getWalletName()).getId();
        DatabaseRun.walletupdateBy(walletId, 2,wallet.getBalance());
    }

   
}
