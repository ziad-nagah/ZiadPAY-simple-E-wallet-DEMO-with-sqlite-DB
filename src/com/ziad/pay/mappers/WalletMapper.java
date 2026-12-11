package com.ziad.pay.mappers;

import com.ziad.pay.DAOs.request.WalletRequestDAO;
import com.ziad.pay.DAOs.risponse.WalletRisponseDAO;
import com.ziad.pay.model.Wallet;

public interface WalletMapper {
	WalletRisponseDAO WalletToWalletRisponseDAO(Wallet wallet);
	WalletRequestDAO waletToWalletRequestDAO(Wallet wallet);
	

}
