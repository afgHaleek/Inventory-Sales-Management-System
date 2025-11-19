package com.daoudz.InventoryApplication.service;

import com.daoudz.InventoryApplication.dto.RegistrationDto;
import com.daoudz.InventoryApplication.entity.user.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    List<User> findAllUsers();
    List<User> searchUsers(String keyword);
    Optional<User> findByEmail(String email);
    User findUserById(Long id);
    RegistrationDto convertUserToRegistrationDto(User user);
    void updateUser(RegistrationDto user);
    void toggleUserStatus(Long id);
    void saveUser(User user);
}
