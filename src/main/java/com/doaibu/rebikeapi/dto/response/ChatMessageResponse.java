package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.entity.ChatMessage;
import com.google.api.services.storage.Storage;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
public class ChatMessageResponse {
    private String id;
    private String content;
    private LocalDateTime timestamp;
    private String senderId;
    private String recipientId;

    public ChatMessageResponse(String id, String content, LocalDateTime timestamp, String senderId, String recipientId) {
        this.id = id;
        this.content = content;
        this.timestamp = timestamp;
        this.senderId = senderId;
        this.recipientId = recipientId;
    }

    public ChatMessageResponse(ChatMessage chat) {
        this.id = chat.getId();
        this.content = chat.getContent();
        this.timestamp = chat.getTimestamp();
        this.senderId = chat.getSender().getId();
        this.recipientId = chat.getRecipient().getId();
    }

}