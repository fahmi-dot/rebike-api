//package com.doaibu.rebikeapi.service.impl;
//
//import com.doaibu.rebikeapi.dto.response.ChatMessageResponse;
//import com.doaibu.rebikeapi.entity.ChatMessage;
//import com.doaibu.rebikeapi.entity.User;
//import com.doaibu.rebikeapi.exception.CustomException;
//import com.doaibu.rebikeapi.repository.ChatMessageRepository;
//import com.doaibu.rebikeapi.repository.UserRepository;
//import com.doaibu.rebikeapi.service.ChatService;
//import com.doaibu.rebikeapi.util.TokenHolder;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//public class ChatServiceImpl implements ChatService {
//
//    private final ChatMessageRepository chatMessageRepository;
//    private final UserRepository userRepository;
//    private final TokenHolder tokenHolder;
//
//    @Override
//    public List<ChatMessageResponse> getChatHistory(String recipientId) {
//        String username = tokenHolder.getUsername();
//        User sender = userRepository.findByUsername(username)
//                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Current user not found."));
//
//        List<ChatMessage> messages = chatMessageRepository.findConversationBetweenUsers(sender.getId(), recipientId);
//
//        return messages.stream()
//                .map(this::mapToResponse)
//                .collect(Collectors.toList());
//    }
//
//    private ChatMessageResponse mapToResponse(ChatMessage message) {
//        return ChatMessageResponse.builder()
//                .id(message.getId())
//                .senderId(message.getSender().getId())
//                .recipientId(message.getRecipient().getId())
//                .content(message.getContent())
//                .timestamp(message.getTimestamp())
//                .type(message.getType())
//                .build();
//    }
//}