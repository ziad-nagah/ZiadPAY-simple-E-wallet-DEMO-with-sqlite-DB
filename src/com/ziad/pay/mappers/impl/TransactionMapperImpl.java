package com.ziad.pay.mappers.impl;
import com.ziad.pay.DAOs.request.TransactionRequestDAO;
import com.ziad.pay.DAOs.risponse.TransactionRisponseDAO;
import com.ziad.pay.mappers.TransactionMapper ;
import com.ziad.pay.model.Transaction;

public class TransactionMapperImpl implements TransactionMapper {

	@Override
	public TransactionRisponseDAO transactionToTransactionRisponseDAO(Transaction transaction) {

		return new TransactionRisponseDAO(transaction.getId(), transaction.getAmount(),transaction.getType(),transaction.getSender(),transaction.getReciver(),transaction.getStatus());
	}

	@Override
	public TransactionRequestDAO transactionToTransactionRequestDAO(Transaction transaction) {

		return new TransactionRequestDAO(transaction.getAmount(),transaction.getType(),transaction.getSender(),transaction.getReciver(),transaction.getStatus());
	}
	

}
