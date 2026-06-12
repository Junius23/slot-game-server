package com.example.slot_game_server.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "free_game_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FreeGameSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 哪個玩家的免費遊戲
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 剩餘免費次數
    @Column(nullable = false)
    private Integer remainingSpins;

    // ACTIVE / FINISHED
    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        if (this.status == null) {
            this.status = "ACTIVE";
        }

        if (this.remainingSpins == null) {
            this.remainingSpins = 0;
        }

        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}