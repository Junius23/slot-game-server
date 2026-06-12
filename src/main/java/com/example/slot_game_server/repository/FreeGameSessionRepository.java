package com.example.slot_game_server.repository;

import com.example.slot_game_server.entity.FreeGameSession;
import com.example.slot_game_server.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FreeGameSessionRepository extends JpaRepository<FreeGameSession, Long> {

    Optional<FreeGameSession> findFirstByUserAndStatusOrderByCreatedAtDesc(User user, String status);
}