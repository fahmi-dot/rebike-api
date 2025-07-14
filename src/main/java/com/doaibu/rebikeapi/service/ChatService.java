package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.response.ChatMessageResponse;
import com.doaibu.rebikeapi.entity.ChatMessage;

import java.util.List;

public interface ChatService {
    ChatMessageResponse save(ChatMessage message);
    List<ChatMessage> getChat(String user1, String user2);
    List<ChatMessage> getLastMessagesForUser(String userId);
}