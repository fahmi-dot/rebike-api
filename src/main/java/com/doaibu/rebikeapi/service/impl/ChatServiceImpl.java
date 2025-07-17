package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.dto.response.ChatMessageResponse;
import com.doaibu.rebikeapi.entity.ChatMessage;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.repository.ChatMessageRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class ChatServiceImpl implements ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public ChatMessageResponse save(ChatMessage message) {

        if (message.getSender() == null || message.getSender().getId() == null) {
            throw new RuntimeException("Sender is missing or invalid");
        }
        if (message.getRecipient() == null || message.getRecipient().getId() == null) {
            throw new RuntimeException("Recipient is missing or invalid");
        }

        User sender = userRepository.findById(message.getSender().getId())
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        User recipient = userRepository.findById(message.getRecipient().getId())
                .orElseThrow(() -> new RuntimeException("Recipient not found"));

        message.setId(UUID.randomUUID().toString());
        message.setSender(sender);
        message.setRecipient(recipient);
        message.setTimestamp(LocalDateTime.now());

        String type = message.getType();
        if (type == null) {
            if (message.getImageUrl() != null && !message.getImageUrl().isBlank()) {
                type = "IMAGE";
            } else {
                type = "TEXT";
            }
            message.setType(type);
        }

        if (!type.equals("TEXT") && !type.equals("IMAGE")) {
            throw new RuntimeException("Invalid message type. Only TEXT or IMAGE allowed.");
        }

        ChatMessage saved = chatMessageRepository.save(message);

        return ChatMessageResponse.builder()
                .id(saved.getId())
                .content(saved.getContent())
                .timestamp(saved.getTimestamp())
                .senderId(sender.getId())
                .recipientId(recipient.getId())
                .type(saved.getType())
                .imageUrl(saved.getImageUrl())
                .build();
    }


    public List<ChatMessage> getChat(String user1, String user2) {
        return chatMessageRepository.findChatBetweenUsers(user1, user2);
    }

    @Override
    public List<ChatMessage> getLastMessagesForUser(String userId) {
        List<ChatMessage> allMessages = chatMessageRepository.findAllMessagesByUser(userId);

        Map<String, ChatMessage> lastMessageMap = new HashMap<>();

        for (ChatMessage message : allMessages) {
            String partnerId = message.getSender().getId().equals(userId)
                    ? message.getRecipient().getId()
                    : message.getSender().getId();

            if (!lastMessageMap.containsKey(partnerId)
                    || message.getTimestamp().isAfter(lastMessageMap.get(partnerId).getTimestamp())) {
                lastMessageMap.put(partnerId, message);
            }
        }

        return new ArrayList<>(lastMessageMap.values());
    }



}