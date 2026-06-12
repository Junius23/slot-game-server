package com.example.slot_game_server.controller;

import com.example.slot_game_server.dto.DepositRequest;
import com.example.slot_game_server.dto.WalletResponse;
import com.example.slot_game_server.dto.WalletTransactionResponse;
import com.example.slot_game_server.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @PostMapping("/deposit")
    public WalletResponse deposit(@RequestBody DepositRequest request) {
        return walletService.deposit(request);
    }

    @GetMapping("/balance")
    public WalletResponse getBalance(@RequestParam String email) {
        return walletService.getBalance(email);
    }

    @GetMapping("/transactions")
    public List<WalletTransactionResponse> getTransactions(@RequestParam String email) {
        return walletService.getTransactions(email);
    }
}