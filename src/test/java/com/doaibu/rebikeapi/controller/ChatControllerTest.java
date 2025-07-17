package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.response.ChatListItemResponse;
import com.doaibu.rebikeapi.dto.response.other.CommonResponse;
import com.doaibu.rebikeapi.entity.ChatMessage;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.repository.ChatMessageRepository;
import com.doaibu.rebikeapi.repository.RoleRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.security.JwtUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ChatControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private ChatMessageRepository chatMessageRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;

    private String user1Token;
    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        chatMessageRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role role = roleRepository.save(Role.builder().name(UserRole.CUSTOMER).build());

        user1 = userRepository.save(User.builder().email("user1@chat.com").username("user1chat").password(passwordEncoder.encode("p")).firstName("User One").roles(Set.of(role)).build());
        user2 = userRepository.save(User.builder().email("user2@chat.com").username("user2chat").password(passwordEncoder.encode("p")).firstName("User Two").roles(Set.of(role)).build());

        user1Token = jwtUtil.generateToken(user1);
    }

    @Test
    void testGetChatList() throws Exception {
        ChatMessage message = new ChatMessage();
        message.setId(UUID.randomUUID().toString());
        message.setSender(user2); // user2 sends a message to user1
        message.setRecipient(user1);
        message.setContent("Hello User One");
        message.setType("TEXT");
        message.setTimestamp(LocalDateTime.now());
        chatMessageRepository.save(message);

        mockMvc.perform(get("/api/chat/list/" + user1.getId())
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk())
                .andDo(result -> {
                    // Note: The /chat/list endpoint in your controller does not use the CommonResponse wrapper.
                    List<ChatListItemResponse> response = objectMapper.readValue(
                            result.getResponse().getContentAsString(), new TypeReference<>() {}
                    );
                    assertEquals(1, response.size());
                    assertEquals("User Two", response.get(0).getChatPartnerName());
                    assertEquals("Hello User One", response.get(0).getLastMessage());
                });
    }

    @Test
    void testUploadChatImage() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "chat-image.png", "image/png", "imagedata".getBytes());

        mockMvc.perform(multipart("/api/chat/upload")
                        .file(file)
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk())
                .andDo(result -> {
                    Map<String, String> response = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<>() {});
                    assertEquals(true, response.get("imageUrl").contains("cloudinary"));
                });
    }
}