package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.entity.ChatMessage;
import com.doaibu.rebikeapi.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void sendMessage(ChatMessage message) {
        ChatMessage saved = chatService.save(message);
        String recipientId = saved.getRecipient().getId();
        String senderId = saved.getSender().getId();

        messagingTemplate.convertAndSend("/topic/messages/" + recipientId, saved);
        messagingTemplate.convertAndSend("/topic/messages/" + senderId, saved);
    }

    @GetMapping("/{user1}/{user2}")
    public ResponseEntity<List<ChatMessage>> getMessages(@PathVariable String user1, @PathVariable String user2) {
        return ResponseEntity.ok(chatService.getChat(user1, user2));
    }
}