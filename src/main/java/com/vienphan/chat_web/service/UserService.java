package com.vienphan.chat_web.service;

import com.vienphan.chat_web.entity.User;
import com.vienphan.chat_web.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return user;
    }
    
    public User registerUser(String username, String password, String email, String fullName) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }
        
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setFullName(fullName);
        user.setOnlineStatus(false);
        user.setLastSeen(LocalDateTime.now());
        
        return userRepository.save(user);
    }
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public List<User> getOnlineUsers() {
        return userRepository.findOnlineUsers();
    }
    
    public List<User> getAllUsersExceptCurrent(String currentUsername) {
        return userRepository.findAllExceptUser(currentUsername);
    }
    
    public void updateOnlineStatus(String username, boolean isOnline) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setOnlineStatus(isOnline);
            user.setLastSeen(LocalDateTime.now());
            userRepository.save(user);
        }
    }
    
    public User createAiBot() {
        Optional<User> aiBotOpt = userRepository.findAiBot();
        if (aiBotOpt.isPresent()) {
            return aiBotOpt.get();
        }
        
        User aiBot = new User();
        aiBot.setUsername("ai-bot");
        aiBot.setPassword(passwordEncoder.encode("ai-bot-password"));
        aiBot.setEmail("ai-bot@chat.com");
        aiBot.setFullName("AI Assistant");
        aiBot.setOnlineStatus(true);
        aiBot.setLastSeen(LocalDateTime.now());
        
        return userRepository.save(aiBot);
    }
    
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}
