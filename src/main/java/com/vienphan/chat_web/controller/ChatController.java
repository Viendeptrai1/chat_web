package com.vienphan.chat_web.controller;

import com.vienphan.chat_web.dto.ChatMessage;
import com.vienphan.chat_web.entity.User;
import com.vienphan.chat_web.service.ChatService;
import com.vienphan.chat_web.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ChatController {
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Autowired
    private ChatService chatService;
    
    @Autowired
    private UserService userService;
    
    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/public")
    public ChatMessage sendMessage(@Payload ChatMessage chatMessage) {
        // Save message to database
        chatService.saveMessage(chatMessage);
        
        // Send to specific user if it's a private message
        if (chatMessage.getReceiver() != null && !chatMessage.getReceiver().isEmpty()) {
            messagingTemplate.convertAndSendToUser(
                chatMessage.getReceiver(), 
                "/queue/messages", 
                chatMessage
            );
        }
        
        return chatMessage;
    }
    
    @MessageMapping("/chat.addUser")
    @SendTo("/topic/public")
    public ChatMessage addUser(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor headerAccessor) {
        // Add username in websocket session
        headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
        
        // Update user online status
        userService.updateOnlineStatus(chatMessage.getSender(), true);
        
        // Broadcast user online status
        messagingTemplate.convertAndSend("/topic/user.status", 
            new UserStatusMessage(chatMessage.getSender(), true));
        
        return chatMessage;
    }
    
    @MessageMapping("/chat.private")
    public void sendPrivateMessage(@Payload ChatMessage chatMessage) {
        // Save message to database
        chatService.saveMessage(chatMessage);
        
        // Send to receiver
        messagingTemplate.convertAndSendToUser(
            chatMessage.getReceiver(), 
            "/queue/messages", 
            chatMessage
        );
        
        // Send back to sender for confirmation
        messagingTemplate.convertAndSendToUser(
            chatMessage.getSender(), 
            "/queue/messages", 
            chatMessage
        );
    }
    
    @GetMapping("/api/users")
    @ResponseBody
    public List<User> getUsers() {
        return userService.getAllUsers();
    }
    
    @GetMapping("/api/users/online")
    @ResponseBody
    public List<User> getOnlineUsers() {
        return userService.getOnlineUsers();
    }
    
    @GetMapping("/api/chat/history")
    @ResponseBody
    public List<ChatMessage> getChatHistory(@RequestParam String user1, @RequestParam String user2) {
        return chatService.getConversationHistory(user1, user2);
    }
    
    @PostMapping("/api/chat/mark-read")
    @ResponseBody
    public Map<String, String> markMessagesAsRead(@RequestParam String receiver, @RequestParam String sender) {
        chatService.markMessagesAsRead(receiver, sender);
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        return response;
    }
    
    public static class UserStatusMessage {
        private String username;
        private boolean online;
        
        public UserStatusMessage(String username, boolean online) {
            this.username = username;
            this.online = online;
        }
        
        // Getters and setters
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public boolean isOnline() { return online; }
        public void setOnline(boolean online) { this.online = online; }
    }
}
