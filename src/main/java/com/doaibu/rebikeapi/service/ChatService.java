package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.response.ChatMessageResponse;
import java.util.List;

public interface ChatService {
    List<ChatMessageResponse> getChatHistory(String recipientId);
}