package com.igor.feed_api.authorization.domain.entities;

import com.igor.feed_api.authorization.domain.enums.UserRole;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import java.time.Instant;

@Entity
@Table(name = "tb_user")
@Getter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id",nullable = false, updatable = false)
    private Long id;

    @Column(name = "username",nullable = false, unique = true)
    private String username;

    @Column(name = "email",nullable = false,unique = true)
    private String email;

    @Column(name = "password",nullable = false)
    private String password;

    @Column(name = "created_at",nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at",nullable = false)
    private Instant updatedAt;

    @Column(name = "active",nullable = false)
    private boolean active;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_role",nullable = false)
    private UserRole userRole;

    protected User(){

    }

    @Builder
    public User(Long id, String username, String email, String password, Instant createdAt, Instant updatedAt, boolean active, UserRole userRole) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.active = active;
        this.userRole = userRole;
    }
}
