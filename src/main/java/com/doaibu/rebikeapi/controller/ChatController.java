package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.dto.response.ChatMessageResponse;
import com.doaibu.rebikeapi.service.ChatService;
import com.doaibu.rebikeapi.service.CloudinaryService;
import com.doaibu.rebikeapi.util.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final CloudinaryService cloudinaryService;
    private final ChatService chatService;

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