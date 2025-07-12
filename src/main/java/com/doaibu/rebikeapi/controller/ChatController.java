package com.doaibu.rebikeapi.controller;


import com.doaibu.rebikeapi.dto.response.ChatMessageResponse;
import com.doaibu.rebikeapi.entity.ChatMessage;
import com.doaibu.rebikeapi.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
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
        ChatMessageResponse response = new ChatMessageResponse(saved); // ✅ DTO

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

}