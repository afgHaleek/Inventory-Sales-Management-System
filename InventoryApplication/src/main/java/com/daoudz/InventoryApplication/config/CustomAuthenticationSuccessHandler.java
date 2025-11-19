package com.daoudz.InventoryApplication.config;

//import com.daoudz.InventoryApplication.entity.user.User;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
//import org.springframework.stereotype.Component;
//
//import java.io.IOException;
//
//@Component
//public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
//    @Override
//    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
//        for (GrantedAuthority auth : authentication.getAuthorities()) {
//            System.out.println("GrantedAuthority: " + auth.getAuthority());
//            String role = auth.getAuthority();
//            if (role.equals("ROLE_ADMIN")) {
//                response.sendRedirect("/admin/dashboard");
//            } else {
//                response.sendRedirect("/staff/dashboard");
//            }
//        }
//    }
//}
