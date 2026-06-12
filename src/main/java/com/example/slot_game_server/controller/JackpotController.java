package com.example.slot_game_server.controller;

import com.example.slot_game_server.dto.JackpotResponse;
import com.example.slot_game_server.service.JackpotService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/jackpot")
@RequiredArgsConstructor
public class JackpotController {

    private final JackpotService jackpotService;

    @GetMapping("/pool")
    public JackpotResponse getPoolAmount() {
        return jackpotService.getPoolAmount();
    }
}