package com.daoudz.InventoryApplication.controller;

import com.daoudz.InventoryApplication.dto.SettingsDto;
import com.daoudz.InventoryApplication.entity.AppSettings;
import com.daoudz.InventoryApplication.serviceImpl.AppSettingsService;
import com.daoudz.InventoryApplication.utilities.SettingsConverter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/settings")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AppSettingsController {

    private final AppSettingsService appSettingsService;

    @GetMapping
    public String showSettingsPage(Model model) {
        SettingsDto settingsDto = SettingsConverter.toDto(appSettingsService.getSettings());
        model.addAttribute("settingsDto", settingsDto);
        model.addAttribute("page", "admin/settings");
        return "layout/base";
    }

    @PostMapping("/update")
    public String updateSettings(
            @ModelAttribute("settingsDto") @Valid SettingsDto settings,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model
            ) {

        if (result.hasErrors()) {
            model.addAttribute("page", "admin/settings");
            model.addAttribute("settingsDto", settings);
            return "layout/base";
        }

        AppSettings appSettings =   SettingsConverter.toEntity(settings);

        try {
            appSettingsService.saveSettings(appSettings, settings.getLogoFileName());
            redirectAttributes.addFlashAttribute("success", "Settings updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update settings: " + e.getMessage());
        }

        return "redirect:/admin/settings";

    }
}
