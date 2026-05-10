package com.booknest.wallet_service.service;

import com.booknest.wallet_service.entity.Statement;
import com.booknest.wallet_service.entity.Wallet;

import java.util.List;

public interface WalletService {

    List<Wallet> getWallets();

    Wallet addWallet(Wallet wallet, Long userId);

    Wallet addMoney(Long walletId, Double amount, String remarks);

    Wallet update(Long walletId, Wallet wallet);

    Wallet getById(Long walletId);

    List<Statement> getStatementsByWalletId(Long walletId);

    List<Statement> getStatements();

    void deleteById(Long walletId);

    Wallet payMoney(Long walletId, Double amount, String orderId, String remarks);

    Wallet getByUserId(Long userId);

    Wallet getWalletByUserId(Long userId); // ← ADD THIS
}