package com.example.slot_game_server.repository;

import com.example.slot_game_server.entity.User;
import com.example.slot_game_server.entity.WalletTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {

    List<WalletTransaction> findByUserOrderByCreatedAtDesc(User user);
}