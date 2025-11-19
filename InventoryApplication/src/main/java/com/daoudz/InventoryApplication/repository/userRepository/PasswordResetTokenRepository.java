package com.daoudz.InventoryApplication.repository.userRepository;

import com.daoudz.InventoryApplication.entity.user.PasswordResetToken;
import com.daoudz.InventoryApplication.entity.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
    Optional<PasswordResetToken> findByUser(User user);
}
