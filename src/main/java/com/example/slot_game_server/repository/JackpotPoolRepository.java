package com.example.slot_game_server.repository;

import com.example.slot_game_server.entity.JackpotPool;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JackpotPoolRepository extends JpaRepository<JackpotPool, Long> {
}