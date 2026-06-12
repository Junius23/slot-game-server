package com.example.slot_game_server.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class GameHistoryResponse {

    private Long roundId;

    private BigDecimal betAmount;

    private BigDecimal winAmount;

    private String symbols;

    private BigDecimal balanceBefore;

    private BigDecimal balanceAfter;

    private LocalDateTime createdAt;
}