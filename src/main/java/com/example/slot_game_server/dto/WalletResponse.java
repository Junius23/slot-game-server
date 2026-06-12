package com.example.slot_game_server.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class WalletResponse {

    private boolean success;

    private String message;

    private BigDecimal balance;
}