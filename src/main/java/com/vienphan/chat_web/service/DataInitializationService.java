package com.vienphan.chat_web.service;

import com.vienphan.chat_web.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

@Service
public class DataInitializationService implements CommandLineRunner {
    
    @Autowired
    private UserService userService;
    
    @Override
    public void run(String... args) throws Exception {
        // Initialize AI bot user
        userService.createAiBot();
        System.out.println("AI Bot initialized successfully");
    }
}
