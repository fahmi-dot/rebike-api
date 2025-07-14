package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.entity.ChatMessage;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.service.ChatService;
import com.doaibu.rebikeapi.service.CloudinaryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChatController.class)
public class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private ChatService chatService;
    @MockBean private SimpMessagingTemplate messagingTemplate;
    @MockBean private CloudinaryService cloudinaryService;

    @Test
    void testGetMessages() throws Exception {
        when(chatService.getChat(anyString(), anyString())).thenReturn(Collections.singletonList(new ChatMessage()));

        mockMvc.perform(get("/api/chat/user1/user2")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void testUploadChatImage() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "hello.txt", MediaType.TEXT_PLAIN_VALUE, "Hello, World!".getBytes());
        when(cloudinaryService.uploadFile(any(), anyString())).thenReturn("http://image.url");

        mockMvc.perform(multipart("/api/chat/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imageUrl").value("http://image.url"));
    }

    @Test
    void testGetChatList() throws Exception {
        User sender = new User();
        sender.setId("user1");
        sender.setFirstName("Sender");
        sender.setLastName("Name");

        User recipient = new User();
        recipient.setId("user2");
        recipient.setFirstName("Recipient");
        recipient.setLastName("Name");

        ChatMessage message = new ChatMessage();
        message.setId("1");
        message.setSender(sender);
        message.setRecipient(recipient);
        message.setContent("Hello");
        message.setTimestamp(LocalDateTime.now());

        when(chatService.getLastMessagesForUser(anyString())).thenReturn(Collections.singletonList(message));

        mockMvc.perform(get("/api/chat/list/user2")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].chatPartnerName").value("Sender Name"));
    }
}