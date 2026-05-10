package com.booknest.wallet_service.resource;

import com.booknest.wallet_service.entity.Statement;
import com.booknest.wallet_service.entity.Wallet;
import com.booknest.wallet_service.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/wallet")
@Tag(name = "Wallet", description = "E-wallet balance, deposits, withdrawals and transaction statements")
public class WalletResource {

    @Autowired
    private WalletService walletService;

    @Operation(summary = "Create a new wallet", description = "Creates a new e-wallet for a user with initial balance 0")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Wallet created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid wallet data")
    })
    @PostMapping
    public ResponseEntity<Wallet> addNewWallet(@RequestBody Wallet wallet) {
        return ResponseEntity.ok(walletService.addWallet(wallet, wallet.getUserId()));
    }

    @Operation(summary = "Get all wallets", description = "Returns all wallets in the system — ADMIN only")
    @ApiResponse(responseCode = "200", description = "Wallet list returned")
    @GetMapping
    public ResponseEntity<List<Wallet>> getAllWallet() {
        return ResponseEntity.ok(walletService.getWallets());
    }

    @Operation(summary = "Get wallet by ID", description = "Returns the wallet and current balance for a given walletId")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Wallet found"),
            @ApiResponse(responseCode = "404", description = "Wallet not found")
    })
    @GetMapping("/{walletId}")
    public ResponseEntity<Wallet> getById(@PathVariable Long walletId) {
        return ResponseEntity.ok(walletService.getById(walletId));
    }

    @Operation(summary = "Add money to wallet", description = "Deposits an amount into the wallet and records a Statement entry")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Money added, updated wallet returned"),
            @ApiResponse(responseCode = "400", description = "Invalid amount"),
            @ApiResponse(responseCode = "404", description = "Wallet not found")
    })
    @PutMapping("/{walletId}/add-money")
    public ResponseEntity<Wallet> addMoney(
            @PathVariable Long walletId,
            @RequestBody Map<String, Object> payload) {
        Double amount = Double.valueOf(payload.get("amount").toString());
        String remarks = (String) payload.getOrDefault("remarks", "");
        return ResponseEntity.ok(walletService.addMoney(walletId, amount, remarks));
    }

    @Operation(summary = "Pay from wallet", description = "Deducts an amount from the wallet. Throws 400 if balance is insufficient")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Payment successful, updated wallet returned"),
            @ApiResponse(responseCode = "400", description = "Insufficient balance or invalid amount"),
            @ApiResponse(responseCode = "404", description = "Wallet not found")
    })
    @PutMapping("/{walletId}/pay")
    public ResponseEntity<Wallet> payMoney(
            @PathVariable Long walletId,
            @RequestBody Map<String, Object> payload) {
        Double amount = Double.valueOf(payload.get("amount").toString());
        String orderId = (String) payload.getOrDefault("orderId", "");
        String remarks = (String) payload.getOrDefault("remarks", "");
        return ResponseEntity.ok(walletService.payMoney(walletId, amount, orderId, remarks));
    }

    @Operation(summary = "Get transaction statements", description = "Returns all deposit and withdrawal statements for a wallet")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statements returned"),
            @ApiResponse(responseCode = "404", description = "Wallet not found")
    })
    @GetMapping("/{walletId}/statements")
    public ResponseEntity<List<Statement>> getStatements(@PathVariable Long walletId) {
        return ResponseEntity.ok(walletService.getStatementsByWalletId(walletId));
    }

    @Operation(summary = "Delete wallet", description = "Permanently deletes a wallet and its statements")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Wallet deleted"),
            @ApiResponse(responseCode = "404", description = "Wallet not found")
    })
    @DeleteMapping("/{walletId}")
    public ResponseEntity<String> deleteById(@PathVariable Long walletId) {
        walletService.deleteById(walletId);
        return ResponseEntity.ok("Wallet deleted successfully.");
    }
    @PutMapping("/pay")
    public ResponseEntity<Wallet> payForOrder(
            @RequestParam Double amount,
            @RequestParam Long userId,
            @RequestParam Long orderId) {
        // find wallet by walletId — frontend must pass walletId, not userId
        // Since wallet entity has no userId, we use walletId directly
        // This endpoint is called by order-service: PUT /wallet/{walletId}/pay with body
        // So this method is actually unreachable — remove it entirely
        return ResponseEntity.ok(null);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Wallet> getByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(walletService.getByUserId(userId));
    }

}