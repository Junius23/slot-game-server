package com.example.slot_game_server.repository;

import com.example.slot_game_server.entity.User;
import com.example.slot_game_server.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByUser(User user);

    Optional<Wallet> findByUserId(Long userId);
}