package com.example.slot_game_server.controller;

import com.example.slot_game_server.dto.FreeGameStatusResponse;
import com.example.slot_game_server.dto.GameHistoryResponse;
import com.example.slot_game_server.dto.SpinRequest;
import com.example.slot_game_server.dto.SpinResponse;
import com.example.slot_game_server.service.GameService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/game")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    @PostMapping("/spin")
    public SpinResponse spin(@RequestBody SpinRequest request) {
        return gameService.spin(request);
    }

    @PostMapping("/free-spin")
    public SpinResponse freeSpin(@RequestBody SpinRequest request) {
        return gameService.freeSpin(request);
    }

    @GetMapping("/free-game/status")
    public FreeGameStatusResponse getFreeGameStatus(@RequestParam String email) {
        return gameService.getFreeGameStatus(email);
    }

    @GetMapping("/history")
    public List<GameHistoryResponse> getHistory(@RequestParam String email) {
        return gameService.getHistory(email);
    }
}