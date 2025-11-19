package com.daoudz.InventoryApplication.utilities;

import com.daoudz.InventoryApplication.dto.SettingsDto;
import com.daoudz.InventoryApplication.entity.AppSettings;
import com.fasterxml.jackson.databind.util.BeanUtil;
import org.springframework.beans.BeanUtils;

public class SettingsConverter {

    public static AppSettings toEntity(SettingsDto settingsDto) {
        AppSettings entity = new AppSettings();
        BeanUtils.copyProperties(settingsDto, entity);
        return entity;
    }


    public static SettingsDto toDto(AppSettings entity) {
        SettingsDto dto = new SettingsDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }


}
