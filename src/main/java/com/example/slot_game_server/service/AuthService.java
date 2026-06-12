package com.example.slot_game_server.service;

import com.example.slot_game_server.dto.AuthResponse;
import com.example.slot_game_server.dto.LoginRequest;
import com.example.slot_game_server.dto.RegisterRequest;
import com.example.slot_game_server.entity.User;
import com.example.slot_game_server.entity.Wallet;
import com.example.slot_game_server.repository.UserRepository;
import com.example.slot_game_server.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final WalletRepository walletRepository;

    private final PasswordEncoder passwordEncoder;

    public AuthResponse register(RegisterRequest request) {

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return new AuthResponse(false, "Email 不能空白");
        }

        if (request.getName() == null || request.getName().isBlank()) {
            return new AuthResponse(false, "名稱不能空白");
        }

        if (request.getPassword() == null || request.getPassword().isBlank()) {
            return new AuthResponse(false, "密碼不能空白");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            return new AuthResponse(false, "Email 已經被註冊");
        }

        User user = User.builder()
                .email(request.getEmail())
                .name(request.getName())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("USER")
                .build();

        User savedUser = userRepository.save(user);

        Wallet wallet = Wallet.builder()
                .user(savedUser)
                .balance(BigDecimal.ZERO)
                .build();

        walletRepository.save(wallet);

        return new AuthResponse(true, "註冊成功，錢包已建立");
    }

    public AuthResponse login(LoginRequest request) {

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return new AuthResponse(false, "Email 不能空白");
        }

        if (request.getPassword() == null || request.getPassword().isBlank()) {
            return new AuthResponse(false, "密碼不能空白");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElse(null);

        if (user == null) {
            return new AuthResponse(false, "帳號不存在");
        }

        boolean passwordMatch = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );

        if (!passwordMatch) {
            return new AuthResponse(false, "密碼錯誤");
        }

        return new AuthResponse(true, "登入成功");
    }
}