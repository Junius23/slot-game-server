package com.example.slot_game_server.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 登入帳號，用 email
    @Column(nullable = false, unique = true)
    private String email;

    // 使用者名稱
    @Column(nullable = false)
    private String name;

    // 密碼，之後會加密
    @Column(nullable = false)
    private String password;

    // 角色：USER / ADMIN
    @Column(nullable = false)
    private String role;

    // 建立時間
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        if (this.role == null) {
            this.role = "USER";
        }
        this.createdAt = LocalDateTime.now();
    }
}