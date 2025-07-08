package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.entity.ChatMessage;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ChatMessageResponse {
    private String id;
    private String senderId;
    private String recipientId;
    private String content;
    private LocalDateTime timestamp;
    private ChatMessage.MessageType type;
}