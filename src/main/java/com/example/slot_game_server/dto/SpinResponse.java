package com.example.slot_game_server.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class SpinResponse {

    private boolean success;

    private String message;

    private List<String> symbols;

    private BigDecimal betAmount;

    private BigDecimal winAmount;

    private BigDecimal balance;

    private boolean freeGameTriggered;

    private Integer remainingFreeSpins;
}