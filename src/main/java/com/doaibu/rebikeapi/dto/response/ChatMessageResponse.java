package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.entity.ChatMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessageResponse {

    private String id;
    private String content;
    private LocalDateTime timestamp;
    private String senderId;
    private String recipientId;
    private String type;
    private String imageUrl;

//    public ChatMessageResponse(String id, String content, LocalDateTime timestamp,
//                               String senderId, String recipientId, String type, String imageUrl) {
//        this.id = id;
//        this.content = content;
//        this.timestamp = timestamp;
//        this.senderId = senderId;
//        this.recipientId = recipientId;
//        this.type = type;
//        this.imageUrl = imageUrl;
//    }

    public ChatMessageResponse(ChatMessage chat) {
        this.id = chat.getId();
        this.content = chat.getContent();
        this.timestamp = chat.getTimestamp();
        this.senderId = chat.getSender().getId();
        this.recipientId = chat.getRecipient().getId();
        this.type = chat.getType();
        this.imageUrl = chat.getImageUrl();
    }

}
