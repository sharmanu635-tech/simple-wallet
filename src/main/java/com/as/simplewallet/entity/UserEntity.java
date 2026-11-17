package com.as.simplewallet.entity;

import com.as.simplewallet.enums.AdminRoleEnums;
import com.as.simplewallet.enums.UserRoleEnums;
import com.as.simplewallet.enums.UserStatusEnums;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer userId;

    @Column(unique = true, nullable = false, length = 10)
    private String mobileNumber;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    // only the BCrypt hash is saved not the real password
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRoleEnums role;

    // empty for normal users only for admin
    @Enumerated(EnumType.STRING)
    private AdminRoleEnums adminRole;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatusEnums status;

    // true until the user changes the temporary password
    @Column(nullable = false)
    private boolean passwordChangeRequired;

    private Integer remainingLoginAttempts;
    private LocalDateTime lockedAt;

    // transaction PIN (empty until the user sets one)
    private String pinHash;
    private Integer remainingPinAttempts;
    private LocalDateTime pinLockedAt;

    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}