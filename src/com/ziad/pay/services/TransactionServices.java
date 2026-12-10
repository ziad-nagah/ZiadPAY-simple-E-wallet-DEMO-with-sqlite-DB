	package com.ziad.pay.services;

import com.ziad.pay.executer.DatabaseRun;
import com.ziad.pay.model.Transaction;
	import com.ziad.pay.model.Wallet;

	public class TransactionServices {

	    // 1. إرسال مبلغ من محفظة لأخرى
	    public Transaction send(Wallet fromWallet, Wallet toWallet, double amount) {
	        if (fromWallet == null || toWallet == null) {
	            throw new IllegalArgumentException("Source and destination wallets cannot be null.");
	        }
	        if (fromWallet == toWallet || fromWallet.getId() == toWallet.getId()) {
	            throw new IllegalArgumentException("Cannot send money to the same wallet.");
	        }
	        if (amount <= 0) {
	            throw new IllegalArgumentException("Amount must be greater than zero.");
	        }
	        if (fromWallet.getBalance() < amount) {
	            throw new IllegalStateException("Insufficient balance in sender wallet.");
	        }

	        fromWallet.setBalance(fromWallet.getBalance() - amount);
	        toWallet.setBalance(toWallet.getBalance() + amount);

	        Transaction tx = new Transaction();
	        tx.setAmount(amount);
	        tx.setSender(fromWallet.getId());
	        tx.setReciver(toWallet.getId());
	        tx.setType("SEND");
	        tx.setStatus("COMPLETED");

	        
	        if(tx.getStatus().equals("COMPLETED")) {
	        	DatabaseRun.walletupdateBy(tx.getSender(), 2, fromWallet.getBalance());
	        	DatabaseRun.walletupdateBy(tx.getSender(), 2, toWallet.getBalance());
	        	DatabaseRun.insertTransaction(tx);
	        }
	        return tx;
	    }

	    // 2. طلب ريفاند على معاملة موجودة
	    public Transaction requestRefund(int originalTransactionId) {
	        Transaction original = DatabaseRun.transactionfindBy(0, originalTransactionId);
	        if (original == null) {
	            throw new IllegalArgumentException("Original transaction not found: " + originalTransactionId);
	        }
	        if (!"COMPLETED".equals(original.getStatus())) {
	            throw new IllegalStateException("Refund can only be requested for a COMPLETED transaction.");
	        }

	        original.setType("REFUND_REQUESTED");
	        original.setStatus("PENDING");
	        DatabaseRun.insertTransaction(original);
	        return original;
	    }

	    // 3. قبول الريفاند وإرجاع المبلغ للمُرسِل
	    public Transaction acceptRefund(int transactionId,boolean choice, Wallet fromWallet, Wallet toWallet) {
	    	
	        if (fromWallet == null || toWallet == null ||fromWallet == null) {
	            throw new IllegalArgumentException("Wallets cannot be null.");
	        }

	        Transaction tx = DatabaseRun.transactionfindBy(0, transactionId);
	        if (tx == null) {
	            throw new IllegalArgumentException("Transaction not found: " + transactionId);
	        }
	        if(!choice)
	        	tx.setStatus("REFUSED");
	    		DatabaseRun.insertTransaction(tx);
	       
	        if (!"REFUND_REQUESTED".equals(tx.getStatus())) {
	            throw new IllegalStateException("Transaction is not in REFUND_REQUESTED state.");
	        }
            
	        double refundAmount = tx.getAmount();
	      

	        fromWallet.setBalance(toWallet.getBalance() - refundAmount);
	        toWallet.setBalance(fromWallet.getBalance() + refundAmount);
	        tx.setStatus("REFUNDED");
	        DatabaseRun.walletupdateBy(tx.getSender(), 2, fromWallet.getBalance());
        	DatabaseRun.walletupdateBy(tx.getSender(), 2, toWallet.getBalance());
        	DatabaseRun.insertTransaction(tx);
            
	        return tx;
	    }

	   
	}

