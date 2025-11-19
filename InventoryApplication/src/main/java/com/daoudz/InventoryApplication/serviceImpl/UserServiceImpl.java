package com.daoudz.InventoryApplication.serviceImpl;

import com.daoudz.InventoryApplication.dto.RegistrationDto;
import com.daoudz.InventoryApplication.entity.user.Role;
import com.daoudz.InventoryApplication.entity.user.User;
import com.daoudz.InventoryApplication.repository.userRepository.RoleRepository;
import com.daoudz.InventoryApplication.repository.userRepository.UserRepository;
import com.daoudz.InventoryApplication.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final  PasswordEncoder passwordEncoder;


    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }
    @Override
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public List<User> searchUsers(String keyword) {
        return userRepository.searchUsers(keyword);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }


    @Override
    public User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public void saveUser(User user) {
        userRepository.save(user);
    }


    @Transactional
    @Override
    public void toggleUserStatus(Long id) {
        User user = findUserById(id);
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
    }

    @Transactional
    @Override
    public void updateUser(RegistrationDto user) {

        User existingUser = findUserById(user.getId());
       User updatedUser = editingUser(user, existingUser, roleRepository);
        userRepository.save(updatedUser);

    }

    public User editingUser(RegistrationDto user, User existingUser, RoleRepository roleRepository) {

        String rawPassword = user.getPassword();
        String confirmPassword = user.getConfirmPassword();

        if (rawPassword != null && !rawPassword.trim().isEmpty()) {
            if (!rawPassword.equals(confirmPassword)) {
                throw new IllegalArgumentException("Password do not Match");
            }
            existingUser.setPassword(passwordEncoder.encode(rawPassword));
        }
        existingUser.setName(user.getName());
        existingUser.setEmail(user.getEmail());
        existingUser.setEnabled(user.isEnabled());
        Set<Role> selectedRoles = user.getRoles().stream().map(roleRepository::findByName).collect(Collectors.toSet());
        existingUser.setRoles(selectedRoles);
        return existingUser;
    }



    @Override
    public RegistrationDto convertUserToRegistrationDto(User user) {
        RegistrationDto registrationDto = new RegistrationDto();
        registrationDto.setId(user.getId());
        registrationDto.setName(user.getName());
        registrationDto.setEmail(user.getEmail());
        registrationDto.setEnabled(user.isEnabled());
        registrationDto.setRoles(user.getRoles().stream().map(Role::getName).toList());
        return registrationDto;
    }



}
