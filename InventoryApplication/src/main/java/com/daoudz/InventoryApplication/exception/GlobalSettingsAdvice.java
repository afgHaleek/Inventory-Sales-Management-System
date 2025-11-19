package com.daoudz.InventoryApplication.exception;

import com.daoudz.InventoryApplication.entity.AppSettings;
import com.daoudz.InventoryApplication.serviceImpl.AppSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalSettingsAdvice {

    private final AppSettingsService settingsService;

    @ModelAttribute("appSettings")
    public AppSettings provideSettings() {
        return settingsService.getSettings();
    }
}
