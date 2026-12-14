package com.ziad.pay.mappers;

import com.ziad.pay.DAOs.WalletDAO;
import com.ziad.pay.DAOs.request.WalletRequestDAO;
import com.ziad.pay.model.Wallet;

public interface WalletMapper {
	WalletDAO WalletToWalletRisponseDAO(Wallet wallet);
	WalletRequestDAO waletToWalletRequestDAO(Wallet wallet);
	

}
