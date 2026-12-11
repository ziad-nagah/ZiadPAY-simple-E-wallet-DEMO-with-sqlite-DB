package com.ziad.pay.mappers;

import com.ziad.pay.DAOs.request.TransactionRequestDAO;
import com.ziad.pay.DAOs.risponse.TransactionRisponseDAO;
import com.ziad.pay.model.Transaction;

public interface TransactionMapper {
	TransactionRisponseDAO transactionToTransactionRisponseDAO(Transaction transaction);
	
	TransactionRequestDAO transactionToTransactionRequestDAO(Transaction transaction);

}
