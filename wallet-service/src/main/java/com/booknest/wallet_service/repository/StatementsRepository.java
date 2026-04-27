package com.booknest.wallet_service.repository;

import com.booknest.wallet_service.entity.Statement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StatementsRepository extends JpaRepository<Statement, Long> {

    Optional<Statement> findByStatementId(Long statementId);

    List<Statement> findByWalletWalletId(Long walletId);

    List<Statement> findByTransactionType(String transactionType);

    List<Statement> findByOrderId(String orderId);
}