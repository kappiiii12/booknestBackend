package com.booknest.wallet_service.service;

import com.booknest.wallet_service.entity.Statement;
import com.booknest.wallet_service.entity.Wallet;
import com.booknest.wallet_service.exception.ResourceNotFoundException;
import com.booknest.wallet_service.exception.InsufficientBalanceException;
import com.booknest.wallet_service.repository.StatementsRepository;
import com.booknest.wallet_service.repository.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WalletServiceImpl implements WalletService {

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private StatementsRepository statementsRepository;

    @Override
    public List<Wallet> getWallets() {
        return walletRepository.findAll();
    }

    @Override
    public Wallet addWallet(Wallet wallet, Long userId) {
        if (wallet.getCurrentBalance() == null) {
            wallet.setCurrentBalance(0.0);
        }
        wallet.setUserId(userId);
        return walletRepository.save(wallet);
    }

    @Override
    public Wallet addMoney(Long walletId, Double amount, String remarks) {
        Wallet wallet = walletRepository.findByWalletId(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with id: " + walletId));

        wallet.setCurrentBalance(wallet.getCurrentBalance() + amount);
        walletRepository.save(wallet);

        Statement statement = new Statement(
                "Deposit", amount, LocalDateTime.now(), null, remarks, wallet
        );
        statementsRepository.save(statement);

        return wallet;
    }

    @Override
    public Wallet update(Long walletId, Wallet updatedWallet) {
        Wallet wallet = walletRepository.findByWalletId(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with id: " + walletId));

        wallet.setCurrentBalance(updatedWallet.getCurrentBalance());
        return walletRepository.save(wallet);
    }

    @Override
    public Wallet getById(Long walletId) {
        return walletRepository.findByWalletId(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with id: " + walletId));
    }

    @Override
    public List<Statement> getStatementsByWalletId(Long walletId) {
        return statementsRepository.findByWalletWalletId(walletId);
    }

    @Override
    public List<Statement> getStatements() {
        return statementsRepository.findAll();
    }

    @Override
    @Transactional
    public void deleteById(Long walletId) {
        walletRepository.findByWalletId(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with id: " + walletId));
        walletRepository.deleteByWalletId(walletId);
    }

    @Override
    public Wallet payMoney(Long walletId, Double amount, String orderId, String remarks) {
        Wallet wallet = walletRepository.findByWalletId(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with id: " + walletId));

        if (wallet.getCurrentBalance() < amount) {
            throw new InsufficientBalanceException(walletId, "Insufficient balance in wallet: " + walletId);
        }

        wallet.setCurrentBalance(wallet.getCurrentBalance() - amount);
        walletRepository.save(wallet);

        Statement statement = new Statement(
                "Withdraw", amount, LocalDateTime.now(), orderId, remarks, wallet
        );
        statementsRepository.save(statement);

        return wallet;
    }

    @Override
    public Wallet getByUserId(Long userId) {
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for user: " + userId));
    }

    @Override
    public Wallet getWalletByUserId(Long userId) {
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Wallet not found for userId: " + userId));
    }
}