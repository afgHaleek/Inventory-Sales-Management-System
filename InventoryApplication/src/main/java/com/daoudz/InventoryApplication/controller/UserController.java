package com.daoudz.InventoryApplication.controller;

import com.daoudz.InventoryApplication.dto.RegistrationDto;
import com.daoudz.InventoryApplication.entity.user.User;
import com.daoudz.InventoryApplication.repository.userRepository.RoleRepository;
import com.daoudz.InventoryApplication.service.UserService;
import com.daoudz.InventoryApplication.utilities.HashIdEncoder;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;


@Controller
@RequestMapping("admin/users")
@PreAuthorize("hasRole('ROLE_ADMIN')")
@AllArgsConstructor
public class UserController {
    private final UserService userService;
    private final RoleRepository roleRepository;
    private final HashIdEncoder hashIdEncoder;


    @GetMapping
    public String getAllUsers(Model model, @RequestParam(defaultValue = "", required = false) String keyword) {
        boolean isSearching = keyword != null && !keyword.isEmpty();
        List<User> users = isSearching ? userService.searchUsers(keyword) : userService.findAllUsers();
        model.addAttribute("users", users);
        model.addAttribute("keyword", keyword);
        model.addAttribute("page", "admin/list-users");
        return "layout/base";
    }

    @GetMapping("edit/{encodedId}")
    public String editUser(@PathVariable String encodedId, Model model) {
        Long id = hashIdEncoder.decode(encodedId);
        User user = userService.findUserById(id);
        RegistrationDto userDto = userService.convertUserToRegistrationDto(user);
        model.addAttribute("registrationDto", userDto);
        model.addAttribute("isEditing", true);
        model.addAttribute("roles", roleRepository.findAll());
        model.addAttribute("page", "admin/register");
        return "layout/base";

    }

    @PostMapping("/update")
    public String updateUser(@ModelAttribute("registrationDto") @Valid RegistrationDto registrationDto, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", roleRepository.findAll());
            model.addAttribute("isEditing", true);
            model.addAttribute("page", "admin/register");
            return "layout/base";
        }

        try {
            userService.updateUser(registrationDto);
            redirectAttributes.addFlashAttribute("success", "User updated successfully");

        } catch (IllegalArgumentException e) {
            model.addAttribute("roles", roleRepository.findAll());
            model.addAttribute("isEditing", true);
            model.addAttribute("page", "admin/register");
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "layout/base";
        }

        return "redirect:/admin/users";
    }

    @GetMapping("toggle-status/{encodedId}")
    public String toggleUserStatus(@PathVariable String encodedId , RedirectAttributes redirectAttributes) {
        Long id = hashIdEncoder.decode(encodedId);
        userService.toggleUserStatus(id);
        redirectAttributes.addFlashAttribute("success", "User status has been changed!");
        return "redirect:/admin/users";
    }

}
