package com.booknest.wallet_service.repository;

import com.booknest.wallet_service.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByWalletId(Long walletId);

    void deleteByWalletId(Long walletId);
    Optional<Wallet> findByUserId(Long userId);

}