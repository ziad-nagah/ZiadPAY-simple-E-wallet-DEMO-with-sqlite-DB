package com.ziad.pay.mappers;

import com.ziad.pay.DAOs.TransactionDAO;
import com.ziad.pay.DAOs.request.TransactionRequestDAO;
import com.ziad.pay.model.Transaction;

public interface TransactionMapper {
	TransactionDAO transactionToTransactionRisponseDAO(Transaction transaction);
	
	TransactionRequestDAO transactionToTransactionRequestDAO(Transaction transaction);

}
