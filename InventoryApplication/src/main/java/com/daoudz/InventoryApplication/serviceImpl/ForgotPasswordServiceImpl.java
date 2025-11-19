package com.daoudz.InventoryApplication.serviceImpl;

import com.daoudz.InventoryApplication.dto.PasswordResetDto;
import com.daoudz.InventoryApplication.entity.user.PasswordResetToken;
import com.daoudz.InventoryApplication.entity.user.User;
import com.daoudz.InventoryApplication.repository.userRepository.PasswordResetTokenRepository;
import com.daoudz.InventoryApplication.service.ForgotPasswordService;
import com.daoudz.InventoryApplication.service.UserService;
import com.daoudz.InventoryApplication.user_service.MailService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ForgotPasswordServiceImpl implements ForgotPasswordService {

    private final UserService userService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final MailService mailService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void sendPasswordResetLink(String email, HttpServletRequest request) {
        Optional< User> existingUser = userService.findByEmail(email);

        if (!existingUser.isPresent()) {
            throw new IllegalArgumentException("No account found with that email.");
        }

        Optional<PasswordResetToken> existingTokenOpt = passwordResetTokenRepository.findByUser(existingUser.get());
        String token = UUID.randomUUID().toString();

        PasswordResetToken tokenEntity;

        if (existingTokenOpt.isPresent()) {
            tokenEntity = existingTokenOpt.get();
            tokenEntity.setToken(token);
            tokenEntity.setExpiryDate(LocalDateTime.now().plusHours(1));
        } else {
            tokenEntity = new PasswordResetToken(token, existingUser.get());
        }

        passwordResetTokenRepository.save(tokenEntity);

        String url = applicationUrl(request);
        String finalUrl = url + "/forgot-password/verify?token=" + token;
        String subject = "Password Reset Request";
        String message = "You have requested to reset your password.\n\n" +
                "Please click the link below to verify yourself.\n" +
                "Note: keep in mind that you have 1 hour to verify, after this period the verification Expires.\n\n" +
                finalUrl;

        try {
            mailService.sendVerificationEmail(existingUser.get(), url, message, subject);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send password reset link", e);
        }

    }

    @Override
    public boolean verifyUser(String token) {
        Optional<PasswordResetToken> resetToken = passwordResetTokenRepository.findByToken(token);

        if (resetToken.isEmpty() || resetToken.get().getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Invalid or expired token");
        }

        User user = resetToken.get().getUser();

        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        return true;
    }

    @Override
    public void handleResetPassword(PasswordResetDto passwordResetDto) {

        if (passwordResetDto.getPassword() != null && !passwordResetDto.getPassword().trim().isEmpty()) {
            if (!passwordResetDto.getPassword().equals(passwordResetDto.getConfirmPassword())) {
                throw new IllegalArgumentException("Password do not Match");
            }

            Optional<PasswordResetToken> tokenOpt = passwordResetTokenRepository.findByToken(passwordResetDto.getToken());
            User existingUser = tokenOpt.get().getUser();
            existingUser.setPassword(passwordEncoder.encode(passwordResetDto.getPassword()));
            userService.saveUser(existingUser);
            passwordResetTokenRepository.delete(tokenOpt.get());

        }

    }


    private String applicationUrl(HttpServletRequest request) {
        return "http://" + request.getServerName() + ":" + request.getServerPort();
    }
}
