package com.daoudz.InventoryApplication.user_service;

import com.daoudz.InventoryApplication.dto.RegistrationDto;
import com.daoudz.InventoryApplication.entity.user.Role;
import com.daoudz.InventoryApplication.entity.user.User;
import com.daoudz.InventoryApplication.entity.user.VerificationToken;
import com.daoudz.InventoryApplication.repository.userRepository.RoleRepository;
import com.daoudz.InventoryApplication.repository.userRepository.UserRepository;
import com.daoudz.InventoryApplication.repository.userRepository.VerificationTokenRepository;
import com.daoudz.InventoryApplication.serviceImpl.UserServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final VerificationTokenRepository tokenRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    @Transactional
    public void registerUser(RegistrationDto registrationDto, HttpServletRequest request) {
        if (!registrationDto.getPassword().equals(registrationDto.getConfirmPassword())) {
            throw new IllegalArgumentException("Password do not Match");
        }
        User user = new User();
        user.setName(registrationDto.getName());
        user.setEmail(registrationDto.getEmail());
        user.setEnabled(false);
        Set<Role> selectedRoles = registrationDto.getRoles().stream().map(roleRepository::findByName).collect(Collectors.toSet());
        user.setRoles(selectedRoles);
        user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        userRepository.save(user);

        String token = UUID.randomUUID().toString();
        VerificationToken verificationToken = new VerificationToken();
        verificationToken.setToken(token);
        verificationToken.setUser(user);
        verificationToken.setExpiryDate(LocalDateTime.now().plusDays(1));
        tokenRepository.save(verificationToken);

        String url = applicationUrl(request);
        String finalUrl = url + "/verify?token=" + token;
        String subject = "Email Verification";
        String message = "You have been registered in the system, please click the link below to verify yourself.\n Note: keep in mind that you have 24 hours to verify, after this period the verification Expires.";
        mailService.sendVerificationEmail(user, url, message, subject);

    }

   public String applicationUrl(HttpServletRequest request) {
        return "http://" + request.getServerName() + ":" + request.getServerPort();
   }

   @Transactional
    public boolean verifyUser(String token) {
        Optional<User> userOptional = userRepository.findByVerificationToken_Token(token);

       if (userOptional.isPresent()) {
           User user = userOptional.get();
           user.setEnabled(true);
           user.setVerificationToken(null);
           userRepository.save(user);
           return true;
       }

       return false;
   }
}
