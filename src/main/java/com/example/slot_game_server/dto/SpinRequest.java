package com.example.slot_game_server.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SpinRequest {

    private String email;

    private BigDecimal betAmount;
}