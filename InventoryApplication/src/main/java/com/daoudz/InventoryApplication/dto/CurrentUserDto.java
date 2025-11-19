package com.daoudz.InventoryApplication.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CurrentUserDto {
    private String name;
    private String email;
}
