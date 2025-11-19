package com.daoudz.InventoryApplication.service;

import com.daoudz.InventoryApplication.dto.PasswordResetDto;
import jakarta.servlet.http.HttpServletRequest;

public interface ForgotPasswordService {
    void sendPasswordResetLink(String email, HttpServletRequest request);
    boolean verifyUser(String token);
    void handleResetPassword(PasswordResetDto passwordResetDto);
}
