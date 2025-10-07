package com.vienphan.chat_web.service;

import com.vienphan.chat_web.dto.ChatMessage;
import com.vienphan.chat_web.entity.Message;
import com.vienphan.chat_web.entity.User;
import com.vienphan.chat_web.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ChatService {
    
    @Autowired
    private MessageRepository messageRepository;
    
    @Autowired
    private UserService userService;
    
    public Message saveMessage(ChatMessage chatMessage) {
        Optional<User> senderOpt = userService.findByUsername(chatMessage.getSender());
        Optional<User> receiverOpt = userService.findByUsername(chatMessage.getReceiver());
        
        if (senderOpt.isEmpty() || receiverOpt.isEmpty()) {
            throw new RuntimeException("Sender or receiver not found");
        }
        
        Message message = new Message();
        message.setSender(senderOpt.get());
        message.setReceiver(receiverOpt.get());
        message.setContent(chatMessage.getContent());
        message.setMessageType(Message.MessageType.valueOf(chatMessage.getMessageType()));
        message.setIsRead(false);
        
        return messageRepository.save(message);
    }
    
    public List<ChatMessage> getConversationHistory(String user1, String user2) {
        Optional<User> user1Opt = userService.findByUsername(user1);
        Optional<User> user2Opt = userService.findByUsername(user2);
        
        if (user1Opt.isEmpty() || user2Opt.isEmpty()) {
            throw new RuntimeException("Users not found");
        }
        
        List<Message> messages = messageRepository.findConversationBetweenUsers(user1Opt.get(), user2Opt.get());
        
        return messages.stream()
                .map(this::convertToChatMessage)
                .collect(Collectors.toList());
    }
    
    public List<ChatMessage> getRecentMessages(String user1, String user2, int limit) {
        Optional<User> user1Opt = userService.findByUsername(user1);
        Optional<User> user2Opt = userService.findByUsername(user2);
        
        if (user1Opt.isEmpty() || user2Opt.isEmpty()) {
            throw new RuntimeException("Users not found");
        }
        
        List<Message> messages = messageRepository.findRecentMessagesBetweenUsers(user1Opt.get(), user2Opt.get());
        
        return messages.stream()
                .limit(limit)
                .map(this::convertToChatMessage)
                .collect(Collectors.toList());
    }
    
    public void markMessagesAsRead(String receiver, String sender) {
        Optional<User> receiverOpt = userService.findByUsername(receiver);
        Optional<User> senderOpt = userService.findByUsername(sender);
        
        if (receiverOpt.isEmpty() || senderOpt.isEmpty()) {
            return;
        }
        
        List<Message> unreadMessages = messageRepository.findConversationBetweenUsers(senderOpt.get(), receiverOpt.get())
                .stream()
                .filter(msg -> msg.getReceiver().getUsername().equals(receiver) && !msg.getIsRead())
                .collect(Collectors.toList());
        
        unreadMessages.forEach(msg -> msg.setIsRead(true));
        messageRepository.saveAll(unreadMessages);
    }
    
    private ChatMessage convertToChatMessage(Message message) {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setSender(message.getSender().getUsername());
        chatMessage.setReceiver(message.getReceiver().getUsername());
        chatMessage.setContent(message.getContent());
        chatMessage.setMessageType(message.getMessageType().name());
        chatMessage.setTimestamp(message.getCreatedAt());
        chatMessage.setMessageId(message.getId());
        return chatMessage;
    }
}
