package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.entity.ChatMessage;

import java.util.List;

public interface ChatService {
    ChatMessage save(ChatMessage message);
    List<ChatMessage> getChat(String user1, String user2);
}