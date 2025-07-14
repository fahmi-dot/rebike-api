package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.entity.ChatMessage;
import com.doaibu.rebikeapi.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatListItemResponse {

    private String chatPartnerId;
    private String chatPartnerName;
    private String chatPartnerImageUrl;
    private String lastMessage;
    private String type;
    private LocalDateTime lastTimestamp;

    public ChatListItemResponse(ChatMessage message, String currentUserId) {
        User partner = message.getSender().getId().equals(currentUserId)
                ? message.getRecipient()
                : message.getSender();

        this.chatPartnerId = partner.getId();
        this.chatPartnerName = buildFullName(partner);
        this.chatPartnerImageUrl = partner.getPhotoUrl();
        this.type = message.getType();
        this.lastMessage = message.getType().equalsIgnoreCase("IMAGE") ? "[Image]" : message.getContent();
        this.lastTimestamp = message.getTimestamp();
    }

    private String buildFullName(User user) {
        if (user.getLastName() != null && !user.getLastName().isBlank()) {
            return user.getFirstName() + " " + user.getLastName();
        } else {
            return user.getFirstName();
        }
    }
}
