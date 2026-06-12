package com.example.slot_game_server.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "game_rounds")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GameRound {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 哪個玩家玩的
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 下注金額
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal betAmount;

    // 中獎金額
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal winAmount;

    // 拉霸結果，例如：CHERRY,LEMON,SEVEN
    @Column(nullable = false)
    private String symbols;

    // 遊戲前餘額
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceBefore;

    // 遊戲後餘額
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceAfter;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}