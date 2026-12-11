	package com.ziad.pay.services;

import com.ziad.pay.DAOs.request.TransactionRequestDAO;
import com.ziad.pay.DAOs.risponse.TransactionRisponseDAO;
import com.ziad.pay.DAOs.risponse.WalletRisponseDAO;
import com.ziad.pay.executer.DatabaseRun;
import com.ziad.pay.mappers.TransactionMapper;


	public class TransactionServices {
		private TransactionMapper transactionMapper;

		private WalletRisponseDAO fromWallet;
		private WalletRisponseDAO toWallet;

	    public TransactionServices( WalletRisponseDAO fromWallet,WalletRisponseDAO toWallet) {
			this.fromWallet =fromWallet;
			this.toWallet =toWallet;
		}

		// 1. إرسال مبلغ من محفظة لأخرى
	    public boolean send(double amount) {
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

	        TransactionRequestDAO tx = new TransactionRequestDAO();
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
	        return true;
	    }

	    // 2. طلب ريفاند على معاملة موجودة
	    public boolean requestRefund(TransactionRisponseDAO original) {
	        TransactionRequestDAO originalTransaction = transactionMapper.transactionToTransactionRequestDAO(DatabaseRun.transactionfindBy(0, original.getId()));
	        if (originalTransaction == null) {
	            throw new IllegalArgumentException("Original transaction not found " );
	        }
	        if (!"COMPLETED".equals(originalTransaction.getStatus())) {
	            throw new IllegalStateException("Refund can only be requested for a COMPLETED transaction.");
	        }

	        originalTransaction.setType("REFUND_REQUESTED");
	        originalTransaction.setStatus("PENDING");
	        DatabaseRun.insertTransaction(originalTransaction);
	        return true;
	    }

	    // 3. قبول الريفاند وإرجاع المبلغ للمُرسِل
	    public boolean acceptRefund(boolean choice , TransactionRisponseDAO transaction) {
	    	
	        if (fromWallet == null || toWallet == null ||fromWallet == null) {
	            throw new IllegalArgumentException("Wallets cannot be null.");
	        }

	        TransactionRequestDAO tx =transactionMapper.transactionToTransactionRequestDAO(DatabaseRun.transactionfindBy(0, transaction.getId()));
	        if (tx == null) {
	            throw new IllegalArgumentException("Transaction not found");
	        }
	        if(!choice) {
	        	tx.setStatus("REFUSED");
	    		DatabaseRun.insertTransaction(tx);
	    		return false;
	    		}
	       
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
            
	        return true;
	    }

	   
	}

