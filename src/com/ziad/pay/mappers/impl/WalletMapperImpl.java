package com.ziad.pay.mappers.impl;

import com.ziad.pay.DAOs.request.WalletRequestDAO;
import com.ziad.pay.DAOs.risponse.WalletRisponseDAO;
import com.ziad.pay.mappers.WalletMapper;
import com.ziad.pay.model.Wallet;

public class WalletMapperImpl implements WalletMapper{

	@Override
	public WalletRisponseDAO WalletToWalletRisponseDAO(Wallet wallet) {
		return new WalletRisponseDAO(wallet.getId(),wallet.getWalletName(),wallet.getUser(),wallet.getBalance());
	}

	@Override
	public WalletRequestDAO waletToWalletRequestDAO(Wallet wallet) {
		return new WalletRequestDAO(wallet.getWalletName(),wallet.getUser(),wallet.getBalance());
	}

}
