package com.example.slot_game_server.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "wallet_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 哪個玩家的交易
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 交易類型：DEPOSIT / BET / WIN
    @Column(nullable = false)
    private String type;

    // 交易金額
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    // 交易前餘額
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceBefore;

    // 交易後餘額
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceAfter;

    // 建立時間
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}