package com.daoudz.InventoryApplication.exception;

import com.daoudz.InventoryApplication.config.CustomUserDetails;
import com.daoudz.InventoryApplication.dto.CurrentUserDto;
import com.daoudz.InventoryApplication.entity.user.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class CurrentUserAdvice {

    @ModelAttribute("currentUser")
    public CurrentUserDto getCurrentUser(@AuthenticationPrincipal Object principal) {
        if (principal instanceof CustomUserDetails userDetails) {
            User user = userDetails.getUser();
            return new CurrentUserDto(user.getName(), user.getEmail());
        }

        return null;
    }
}
