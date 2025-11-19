package com.daoudz.InventoryApplication.controller;

import com.daoudz.InventoryApplication.dto.PasswordResetDto;
import com.daoudz.InventoryApplication.entity.user.PasswordResetToken;
import com.daoudz.InventoryApplication.entity.user.User;
import com.daoudz.InventoryApplication.repository.userRepository.PasswordResetTokenRepository;
import com.daoudz.InventoryApplication.service.ForgotPasswordService;
import com.daoudz.InventoryApplication.service.UserService;
import com.daoudz.InventoryApplication.user_service.MailService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;



@Controller
@RequiredArgsConstructor
public class ForgotPasswordController {
    private final ForgotPasswordService forgotPasswordService;

    @GetMapping("/forgot-password")
    public String ShowForgotPassword() {
        return "/auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam("email") String email, Model model, HttpServletRequest request) {

        try {
            forgotPasswordService.sendPasswordResetLink(email, request);
            model.addAttribute("message", "Password reset link has been sent to your email");
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            return "/auth/forgot-password";
        }

        return "/auth/forgot-password";
    }

    @GetMapping("/forgot-password/verify")
    public String verifyUser(@RequestParam("token") String token, Model model, RedirectAttributes redirectAttributes) {


        try {
            if (forgotPasswordService.verifyUser(token)) {
                return "redirect:/forgot-password/change-password?token=" + token;
            } else {
                redirectAttributes.addFlashAttribute("error", "Invalid token");
                return "/auth/verify-error";
            }
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "/auth/verify-error";
        }
    }

    @GetMapping("/forgot-password/change-password")
    public String changePassword(@RequestParam("token") String token, Model model) {
        System.out.println("reset token received " + token);
        PasswordResetDto dto = new PasswordResetDto();
        dto.setToken(token);
        model.addAttribute("passwordResetDto", dto);
        return "/auth/change-password";
    }

    @PostMapping("/forgot-password/reset-password")
    public String handleResetPassword(
            @ModelAttribute("passwordResetDto") @Valid PasswordResetDto passwordResetDto,
            BindingResult result,
            Model model
            ) {

        if (result.hasErrors()) {
            return "/auth/change-password";
        }

        try {
            forgotPasswordService.handleResetPassword(passwordResetDto);
            return "redirect:/login?resetSuccess";
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            return "/auth/change-password";
        }

    }


}
