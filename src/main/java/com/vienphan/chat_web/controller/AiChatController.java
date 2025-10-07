package com.vienphan.chat_web.controller;

import com.vienphan.chat_web.dto.ChatMessage;
import com.vienphan.chat_web.service.AiService;
import com.vienphan.chat_web.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class AiChatController {
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Autowired
    private AiService aiService;
    
    @Autowired
    private ChatService chatService;
    
    @MessageMapping("/chat.ai")
    public void handleAiMessage(ChatMessage chatMessage) {
        // Save user message to database
        chatService.saveMessage(chatMessage);
        
        // Get AI response
        String aiResponse = aiService.getAiResponse(chatMessage.getContent());
        
        // Create AI response message
        ChatMessage aiMessage = new ChatMessage();
        aiMessage.setSender("ai-bot");
        aiMessage.setReceiver(chatMessage.getSender());
        aiMessage.setContent(aiResponse);
        aiMessage.setMessageType("AI_RESPONSE");
        
        // Save AI response to database
        chatService.saveMessage(aiMessage);
        
        // Send AI response back to user
        messagingTemplate.convertAndSendToUser(
            chatMessage.getSender(), 
            "/queue/messages", 
            aiMessage
        );
    }
}
