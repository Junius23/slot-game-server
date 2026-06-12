package com.example.slot_game_server.service;

import com.example.slot_game_server.dto.DepositRequest;
import com.example.slot_game_server.dto.WalletResponse;
import com.example.slot_game_server.dto.WalletTransactionResponse;
import com.example.slot_game_server.entity.User;
import com.example.slot_game_server.entity.Wallet;
import com.example.slot_game_server.entity.WalletTransaction;
import com.example.slot_game_server.repository.UserRepository;
import com.example.slot_game_server.repository.WalletRepository;
import com.example.slot_game_server.repository.WalletTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final UserRepository userRepository;

    private final WalletRepository walletRepository;

    private final WalletTransactionRepository walletTransactionRepository;

    public WalletResponse deposit(DepositRequest request) {

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return new WalletResponse(false, "Email 不能空白", BigDecimal.ZERO);
        }

        if (request.getAmount() == null) {
            return new WalletResponse(false, "儲值金額不能空白", BigDecimal.ZERO);
        }

        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return new WalletResponse(false, "儲值金額必須大於 0", BigDecimal.ZERO);
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElse(null);

        if (user == null) {
            return new WalletResponse(false, "找不到使用者", BigDecimal.ZERO);
        }

        Wallet wallet = walletRepository.findByUser(user)
                .orElse(null);

        if (wallet == null) {
            return new WalletResponse(false, "找不到錢包", BigDecimal.ZERO);
        }

        BigDecimal balanceBefore = wallet.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(request.getAmount());

        wallet.setBalance(balanceAfter);
        walletRepository.save(wallet);

        WalletTransaction transaction = WalletTransaction.builder()
                .user(user)
                .type("DEPOSIT")
                .amount(request.getAmount())
                .balanceBefore(balanceBefore)
                .balanceAfter(balanceAfter)
                .build();

        walletTransactionRepository.save(transaction);

        return new WalletResponse(true, "儲值成功", balanceAfter);
    }

    public WalletResponse getBalance(String email) {

        if (email == null || email.isBlank()) {
            return new WalletResponse(false, "Email 不能空白", BigDecimal.ZERO);
        }

        User user = userRepository.findByEmail(email)
                .orElse(null);

        if (user == null) {
            return new WalletResponse(false, "找不到使用者", BigDecimal.ZERO);
        }

        Wallet wallet = walletRepository.findByUser(user)
                .orElse(null);

        if (wallet == null) {
            return new WalletResponse(false, "找不到錢包", BigDecimal.ZERO);
        }

        return new WalletResponse(true, "查詢成功", wallet.getBalance());
    }

    public List<WalletTransactionResponse> getTransactions(String email) {

        User user = userRepository.findByEmail(email)
                .orElse(null);

        if (user == null) {
            return new ArrayList<>();
        }

        List<WalletTransaction> transactions =
                walletTransactionRepository.findByUserOrderByCreatedAtDesc(user);

        List<WalletTransactionResponse> responses = new ArrayList<>();

        for (WalletTransaction transaction : transactions) {
            WalletTransactionResponse response = new WalletTransactionResponse(
                    transaction.getId(),
                    transaction.getType(),
                    transaction.getAmount(),
                    transaction.getBalanceBefore(),
                    transaction.getBalanceAfter(),
                    transaction.getCreatedAt()
            );

            responses.add(response);
        }

        return responses;
    }
}