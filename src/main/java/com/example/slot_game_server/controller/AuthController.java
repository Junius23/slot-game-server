package com.example.slot_game_server.controller;

import com.example.slot_game_server.dto.AuthResponse;
import com.example.slot_game_server.dto.LoginRequest;
import com.example.slot_game_server.dto.RegisterRequest;
import com.example.slot_game_server.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
}