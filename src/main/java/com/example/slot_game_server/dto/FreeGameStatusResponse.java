package com.example.slot_game_server.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class FreeGameStatusResponse {

    private boolean success;

    private String message;

    private Integer remainingSpins;

    private String status;
}