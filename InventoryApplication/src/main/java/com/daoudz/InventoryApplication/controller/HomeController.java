package com.daoudz.InventoryApplication.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/login")
    public String home(){
        return "/auth/login";
    }

    @GetMapping("/access-denied")
    public String accessDenied(){
        return "/auth/access-denied";
    }




}
