package com.booknest.wallet_service.service;

import com.booknest.wallet_service.entity.Statement;
import com.booknest.wallet_service.entity.Wallet;
import com.booknest.wallet_service.exception.ResourceNotFoundException;
import com.booknest.wallet_service.repository.StatementsRepository;
import com.booknest.wallet_service.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("WalletServiceImpl Unit Tests")
class WalletServiceImplTest {

    @Mock private WalletRepository walletRepository;
    @Mock private StatementsRepository statementsRepository;

    @InjectMocks private WalletServiceImpl walletService;

    private Wallet sampleWallet;

    @BeforeEach
    void setUp() {
        sampleWallet = new Wallet();
        sampleWallet.setWalletId(1L);
        sampleWallet.setUserId(10L);
        sampleWallet.setCurrentBalance(500.0);
    }

    // ── Get All Wallets ───────────────────────────────────────────────────────

    @Test
    @DisplayName("getWallets: returns all wallets")
    void getWallets_returnsList() {
        when(walletRepository.findAll()).thenReturn(List.of(sampleWallet));

        List<Wallet> result = walletService.getWallets();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getWalletId()).isEqualTo(1L);
    }

    // ── Add Wallet ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("addWallet: sets userId and saves with provided balance")
    void addWallet_setsUserIdAndBalance() {
        Wallet newWallet = new Wallet(200.0);
        when(walletRepository.save(any(Wallet.class))).thenAnswer(inv -> {
            Wallet w = inv.getArgument(0);
            w.setWalletId(2L);
            return w;
        });

        Wallet result = walletService.addWallet(newWallet, 20L);

        assertThat(result.getUserId()).isEqualTo(20L);
        assertThat(result.getCurrentBalance()).isEqualTo(200.0);
    }

    @Test
    @DisplayName("addWallet: sets default balance of 0 when currentBalance is null")
    void addWallet_setsDefaultBalanceWhenNull() {
        Wallet newWallet = new Wallet();
        newWallet.setCurrentBalance(null);

        when(walletRepository.save(any(Wallet.class))).thenAnswer(inv -> inv.getArgument(0));

        Wallet result = walletService.addWallet(newWallet, 21L);

        assertThat(result.getCurrentBalance()).isEqualTo(0.0);
        assertThat(result.getUserId()).isEqualTo(21L);
    }

    // ── Add Money ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("addMoney: increases balance and creates deposit statement")
    void addMoney_increasesBalance_createsStatement() {
        when(walletRepository.findByWalletId(1L)).thenReturn(Optional.of(sampleWallet));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(inv -> inv.getArgument(0));
        when(statementsRepository.save(any(Statement.class))).thenAnswer(inv -> inv.getArgument(0));

        Wallet result = walletService.addMoney(1L, 200.0, "Test deposit");

        assertThat(result.getCurrentBalance()).isEqualTo(700.0);
        verify(statementsRepository).save(any(Statement.class));
    }

    @Test
    @DisplayName("addMoney: throws ResourceNotFoundException when wallet not found")
    void addMoney_notFound_throws() {
        when(walletRepository.findByWalletId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> walletService.addMoney(99L, 100.0, "Test"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ── Update Wallet ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("update: changes balance and saves")
    void update_changesBalance() {
        Wallet updated = new Wallet(999.0);
        when(walletRepository.findByWalletId(1L)).thenReturn(Optional.of(sampleWallet));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(inv -> inv.getArgument(0));

        Wallet result = walletService.update(1L, updated);

        assertThat(result.getCurrentBalance()).isEqualTo(999.0);
    }

    @Test
    @DisplayName("update: throws ResourceNotFoundException when wallet not found")
    void update_notFound_throws() {
        when(walletRepository.findByWalletId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> walletService.update(99L, new Wallet(100.0)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ── Get By Id ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getById: returns wallet when found")
    void getById_found() {
        when(walletRepository.findByWalletId(1L)).thenReturn(Optional.of(sampleWallet));

        Wallet result = walletService.getById(1L);

        assertThat(result.getWalletId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getById: throws ResourceNotFoundException when wallet not found")
    void getById_notFound_throws() {
        when(walletRepository.findByWalletId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> walletService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ── Get Statements ────────────────────────────────────────────────────────

    @Test
    @DisplayName("getStatementsByWalletId: returns all statements for wallet")
    void getStatementsByWalletId_returnsList() {
        Statement stmt = new Statement("Deposit", 100.0, LocalDateTime.now(), null, "Test", sampleWallet);
        when(statementsRepository.findByWalletWalletId(1L)).thenReturn(List.of(stmt));

        List<Statement> result = walletService.getStatementsByWalletId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTransactionType()).isEqualTo("Deposit");
    }

    @Test
    @DisplayName("getStatements: returns all statements")
    void getStatements_returnsList() {
        Statement stmt = new Statement("Withdraw", 50.0, LocalDateTime.now(), "ORD-1", "Payment", sampleWallet);
        when(statementsRepository.findAll()).thenReturn(List.of(stmt));

        List<Statement> result = walletService.getStatements();

        assertThat(result).hasSize(1);
    }

    // ── Delete Wallet ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteById: finds and deletes wallet successfully")
    void deleteById_success() {
        when(walletRepository.findByWalletId(1L)).thenReturn(Optional.of(sampleWallet));

        walletService.deleteById(1L);

        verify(walletRepository).deleteByWalletId(1L);
    }

    @Test
    @DisplayName("deleteById: throws ResourceNotFoundException when wallet not found")
    void deleteById_notFound_throws() {
        when(walletRepository.findByWalletId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> walletService.deleteById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ── Pay Money ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("payMoney: deducts balance and creates withdraw statement")
    void payMoney_success_deductsBalance_createsStatement() {
        when(walletRepository.findByWalletId(1L)).thenReturn(Optional.of(sampleWallet));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(inv -> inv.getArgument(0));
        when(statementsRepository.save(any(Statement.class))).thenAnswer(inv -> inv.getArgument(0));

        Wallet result = walletService.payMoney(1L, 200.0, "ORD-10", "Payment for order");

        assertThat(result.getCurrentBalance()).isEqualTo(300.0);
        verify(statementsRepository).save(any(Statement.class));
    }

    @Test
    @DisplayName("payMoney: throws RuntimeException when balance insufficient")
    void payMoney_insufficientBalance_throws() {
        when(walletRepository.findByWalletId(1L)).thenReturn(Optional.of(sampleWallet));

        assertThatThrownBy(() -> walletService.payMoney(1L, 1000.0, "ORD-11", "Big payment"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Insufficient balance");
    }

    @Test
    @DisplayName("payMoney: throws ResourceNotFoundException when wallet not found")
    void payMoney_notFound_throws() {
        when(walletRepository.findByWalletId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> walletService.payMoney(99L, 100.0, "ORD-1", "Test"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ── Get By UserId ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("getByUserId: returns wallet for given userId")
    void getByUserId_found() {
        when(walletRepository.findByUserId(10L)).thenReturn(Optional.of(sampleWallet));

        Wallet result = walletService.getByUserId(10L);

        assertThat(result.getUserId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("getByUserId: throws ResourceNotFoundException when user has no wallet")
    void getByUserId_notFound_throws() {
        when(walletRepository.findByUserId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> walletService.getByUserId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("getWalletByUserId: returns wallet for given userId")
    void getWalletByUserId_found() {
        when(walletRepository.findByUserId(10L)).thenReturn(Optional.of(sampleWallet));

        Wallet result = walletService.getWalletByUserId(10L);

        assertThat(result.getWalletId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getWalletByUserId: throws ResourceNotFoundException when not found")
    void getWalletByUserId_notFound_throws() {
        when(walletRepository.findByUserId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> walletService.getWalletByUserId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}
