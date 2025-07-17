package com.doaibu.rebikeapi.dto.request;

import lombok.Data;

@Data
public class ChatMessageRequest {
    private String senderId;
    private String recipientId;
    private String content;
    private String imageUrl;
    private String type;

    @Override
    public String toString() {
        return "ChatMessageRequest{" +
                "senderId='" + senderId + '\'' +
                ", recipientId='" + recipientId + '\'' +
                ", content='" + content + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", type='" + type + '\'' +
                '}';
    }
}