package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.dto.response.ChatMessageResponse;
import com.doaibu.rebikeapi.entity.ChatMessage;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.repository.ChatMessageRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.ChatService;
import com.doaibu.rebikeapi.service.CloudinaryService;
import com.doaibu.rebikeapi.service.NotificationService;
import com.doaibu.rebikeapi.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatMessageRepository chatMessageRepository;
    private final CloudinaryService cloudinaryService;
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final ChatService chatService;

    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload ChatMessage chatMessage) {
        chatMessage.setTimestamp(LocalDateTime.now());
        chatMessageRepository.save(chatMessage);

        String destination = "/queue/messages/" + chatMessage.getRecipient().getId();
        messagingTemplate.convertAndSend(destination, chatMessage);

        try {
            Optional<User> recipientOptional = userRepository.findById(chatMessage.getRecipient().getId());
            if (recipientOptional.isPresent()) {
                User recipient = recipientOptional.get();
                String fcmToken = recipient.getFcmToken();

                if (fcmToken != null && !fcmToken.isEmpty()) {
                    String senderName = chatMessage.getSender().getFirstName();
                    String messageContent = chatMessage.getType() == ChatMessage.MessageType.TEXT
                            ? chatMessage.getContent()
                            : "Mengirim gambar...";
                    notificationService.sendNotification(
                            fcmToken,
                            "Pesan baru dari " + senderName,
                            messageContent,
                            Map.of("senderId", chatMessage.getSender().getId(), "screen", "ChatScreen")
                    );
                }
            }
        } catch (Exception e) {
            System.err.println("Gagal mengirim push notification untuk chat: " + e.getMessage());
        }
    }

    @PostMapping("/api/chat/upload-image")
    public ResponseEntity<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        String fileUrl = cloudinaryService.uploadFile(file, "chat_images");
        Map<String, String> response = Map.of("url", fileUrl);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/chat/history/{recipientId}")
    @ResponseBody
    public ResponseEntity<?> getChatHistory(@PathVariable String recipientId) {
        List<ChatMessageResponse> response = chatService.getChatHistory(recipientId);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Chat history retrieved successfully",
                response
        );
    }
}