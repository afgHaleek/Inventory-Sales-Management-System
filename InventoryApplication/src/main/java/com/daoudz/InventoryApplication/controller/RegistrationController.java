package com.daoudz.InventoryApplication.controller;

import com.daoudz.InventoryApplication.config.CustomUserDetails;
import com.daoudz.InventoryApplication.dto.RegistrationDto;
import com.daoudz.InventoryApplication.repository.userRepository.RoleRepository;
import com.daoudz.InventoryApplication.service.ActivityLogService;
import com.daoudz.InventoryApplication.user_service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class RegistrationController {

    private final UserService userService;
    private final RoleRepository roleRepository;
    private final ActivityLogService activityLogService;

    @GetMapping("/admin/users/register")
    public String register(Model model, @RequestParam(value = "success", required = false) String success, @RequestParam(value = "error", required = false) String error) {
        model.addAttribute("registrationDto", new RegistrationDto());
        model.addAttribute("roles", roleRepository.findAll());
        model.addAttribute("isEditing", false);

        if (success != null) model.addAttribute("message", "Registration Email has been sent");

        model.addAttribute("page", "admin/register");


        return "layout/base";
    }

    @PostMapping("/admin/users/register")
    public String register(@AuthenticationPrincipal CustomUserDetails userDetails, @ModelAttribute("registrationDto") @Valid RegistrationDto registrationDto, BindingResult bindingResult, Model model, HttpServletRequest request, RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.registrationDto", bindingResult);
            redirectAttributes.addFlashAttribute("registrationDto", registrationDto);
            model.addAttribute("page", "admin/register");
            model.addAttribute("roles", roleRepository.findAll());
            return "layout/base";
        }

        try{
            userService.registerUser(registrationDto, request);
            activityLogService.log("New User " + registrationDto.getName() + " "  + " has registered", userDetails.getUser());
            return "redirect:/admin/users/register?success";
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", "User already exists");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "Password do not match");
        }
        catch (Exception e){
            redirectAttributes.addFlashAttribute("error", "An Unexpected Error Occurred");
        }

        redirectAttributes.addFlashAttribute("registrationDto", registrationDto);
        return "redirect:/admin/users/register?error";

    }

    @GetMapping("/verify")
    public String verifyUser(@RequestParam("token") String token, RedirectAttributes redirectAttributes) {

        if (userService.verifyUser(token)) {
            redirectAttributes.addFlashAttribute("message", "Your account has been verified");
            return "redirect:/login";
        }else {
            redirectAttributes.addFlashAttribute("error", "Invalid token");
            return "redirect:/verify-error";
        }

    }

    @GetMapping("/verify-error")
    public String verifyError(){
        return "/auth/verify-error";
    }



}
