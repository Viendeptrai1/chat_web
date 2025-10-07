package com.vienphan.chat_web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
    private String sender;
    private String receiver;
    private String content;
    private String messageType;
    private LocalDateTime timestamp;
    private Long messageId;
    
    public ChatMessage(String sender, String receiver, String content) {
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.messageType = "TEXT";
        this.timestamp = LocalDateTime.now();
    }
}
