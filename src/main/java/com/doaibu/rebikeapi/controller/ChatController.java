package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.dto.response.ChatListItemResponse;
import com.doaibu.rebikeapi.dto.response.ChatMessageResponse;
import com.doaibu.rebikeapi.entity.ChatMessage;
import com.doaibu.rebikeapi.service.ChatService;
import com.doaibu.rebikeapi.service.CloudinaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Controller
@RestController
@RequestMapping(Endpoint.CHAT)
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private CloudinaryService cloudinaryService;

    @MessageMapping("/chat.send")
    public void sendMessage(ChatMessage message) {
        ChatMessageResponse response = chatService.save(message);

        messagingTemplate.convertAndSend("/topic/messages/" + response.getRecipientId(), response);
        messagingTemplate.convertAndSend("/topic/messages/" + response.getSenderId(), response);
    }

    @GetMapping("/{user1}/{user2}")
    public ResponseEntity<List<ChatMessageResponse>> getMessages(
            @PathVariable String user1,
            @PathVariable String user2) {

        List<ChatMessage> rawMessages = chatService.getChat(user1, user2);
        List<ChatMessageResponse> responses = rawMessages.stream()
                .map(ChatMessageResponse::new)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadChatImage(@RequestParam("file") MultipartFile file) {
        String imageUrl = cloudinaryService.uploadFile(file, "chat-images");
        return ResponseEntity.ok(Map.of("imageUrl", imageUrl));
    }

    @GetMapping("/list/{userId}")
    public ResponseEntity<List<ChatListItemResponse>> getChatList(
            @PathVariable String userId,
            @RequestParam(required = false) String query
    ) {
        List<ChatMessage> messages = chatService.getLastMessagesForUser(userId);

        List<ChatListItemResponse> response = messages.stream()
                .map(msg -> new ChatListItemResponse(msg, userId))
                .filter(item -> {
                    if (query == null || query.isBlank()) return true;
                    return item.getChatPartnerName().toLowerCase().contains(query.toLowerCase());
                })
                .sorted((a, b) -> b.getLastTimestamp().compareTo(a.getLastTimestamp()))
                .toList();

        return ResponseEntity.ok(response);
    }
}