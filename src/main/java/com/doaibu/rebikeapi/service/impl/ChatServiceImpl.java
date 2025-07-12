package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.entity.ChatMessage;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.repository.ChatMessageRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ChatServiceImpl implements ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private UserRepository userRepository;

    public ChatMessage save(ChatMessage message) {
        User sender = userRepository.findById(message.getSender().getId())
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        User recipient = userRepository.findById(message.getRecipient().getId())
                .orElseThrow(() -> new RuntimeException("Recipient not found"));

        if (sender.hasRole("CUSTOMER") && recipient.hasRole("CUSTOMER")) {
            throw new RuntimeException("Customer cannot chat with another customer");
        }
        if (sender.hasRole("PARTNER") && recipient.hasRole("PARTNER")) {
            throw new RuntimeException("Partner cannot chat with another partner");
        }

        message.setId(UUID.randomUUID().toString());
        message.setSender(sender);
        message.setRecipient(recipient);
        message.setTimestamp(LocalDateTime.now());

        return chatMessageRepository.save(message);
    }

    public List<ChatMessage> getChat(String user1, String user2) {
        return chatMessageRepository.findChatBetweenUsers(user1, user2);
    }
}