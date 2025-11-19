package com.daoudz.InventoryApplication.user_service;

import com.daoudz.InventoryApplication.entity.user.User;
import com.daoudz.InventoryApplication.entity.user.VerificationToken;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    public  void sendVerificationEmail(User user, String appUrl, String message, String subject) {

        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(user.getEmail());
        mailMessage.setSubject(subject);
        mailMessage.setText(
                "Hello " + user.getName() + "," +
                        message + "\n"
        );

        try{
            mailSender.send(mailMessage);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Filed to send verification email to " + user.getEmail());
        }
    }
}
