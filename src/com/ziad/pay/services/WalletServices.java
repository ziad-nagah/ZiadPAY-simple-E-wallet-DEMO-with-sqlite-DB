package com.ziad.pay.services;

import com.ziad.pay.executer.DatabaseRun;
import com.ziad.pay.model.User;
import com.ziad.pay.model.Wallet;

public class WalletServices {
    private final User user;
    private final Wallet wallet;

    // IoC via Constructor Injection
    public WalletServices(User user, Wallet wallet) {
        this.user = user;
        this.wallet = wallet;
    }

    // إنشاء محفظة جديدة وربطها بالمستخدم الحالي
    public Wallet createWallet(String walletName, double initialBalance) {
        if (this.user == null) {
            throw new IllegalStateException("Connect a user first before creating a wallet.");
        }
        if (walletName == null || walletName.isBlank()) {
            throw new IllegalArgumentException("Wallet name cannot be empty.");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        wallet.setWalletName(walletName);
        wallet.setBalance(initialBalance);
        DatabaseRun.insertWallet(wallet);
        return wallet;
    }
    // دالة خفيفة لربط حساب المستخدم بالمحفظة
    public void connectToUser(Wallet wallet) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }
        if (wallet == null) {
            throw new IllegalArgumentException("Wallet cannot be null.");
        }
        wallet.setId(DatabaseRun.walletfindBy(1, user.getId()).getId()); 
        wallet.setUser(user.getId());
        DatabaseRun.walletupdateBy(wallet.getId(), 1, wallet.getUser());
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
        DatabaseRun.walletupdateBy(wallet.getId(), 2,wallet.getBalance());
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
        DatabaseRun.walletupdateBy(wallet.getId(), 2,wallet.getBalance());
    }

   
}
