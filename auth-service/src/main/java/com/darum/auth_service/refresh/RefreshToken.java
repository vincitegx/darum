package com.darum.auth_service.refresh;

import com.darum.auth_service.user.Users;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "refresh_token", uniqueConstraints = {
        @UniqueConstraint(name = "refresh_token_unique", columnNames = "token")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @JsonIgnore
    @Column(name = "token", nullable = false, unique = true)
    private String token;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private Users user;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Override
    public String toString() {
        return "RefreshToken{" +
                "user=" + user.getPublicId() +
                ", expiresAt=" + expiresAt +
                '}';
    }
}