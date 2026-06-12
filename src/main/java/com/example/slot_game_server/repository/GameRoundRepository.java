package com.example.slot_game_server.repository;

import com.example.slot_game_server.entity.GameRound;
import com.example.slot_game_server.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameRoundRepository extends JpaRepository<GameRound, Long> {

    List<GameRound> findByUserOrderByCreatedAtDesc(User user);
}