package com.daoudz.InventoryApplication.serviceImpl;

import com.daoudz.InventoryApplication.dto.SettingsDto;
import com.daoudz.InventoryApplication.entity.AppSettings;
import com.daoudz.InventoryApplication.repository.AppSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AppSettingsService {


    @Value("${app.upload.dir}")
    private String uploadDir;

    private final AppSettingsRepository settingsRepository;

    public AppSettings getSettings() {
        return settingsRepository.findById(1L)
                .orElseGet(() -> {
                    AppSettings defaultSettings = new AppSettings();
                    return settingsRepository.save(defaultSettings);
                });

    }

    public AppSettings saveSettings(AppSettings settings, MultipartFile logoFile) throws IOException {

        settings.setId(1L);

        if (logoFile != null && !logoFile.isEmpty()) {
            String fileName = UUID.randomUUID() + "-" + logoFile.getOriginalFilename();
            Path path = Paths.get(uploadDir, fileName);
            Files.write(path, logoFile.getBytes());

            settings.setLogoFileName(fileName);
        } else if (settings.getLogoFileName() == null || settings.getLogoFileName().isBlank()) {
            // User did NOT upload anything AND no logo is set yet → set default
            settings.setLogoFileName("logo.png");
        }

        return settingsRepository.save(settings);

    }




}
