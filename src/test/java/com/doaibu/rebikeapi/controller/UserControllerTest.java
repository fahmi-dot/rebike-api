package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.request.ChangePasswordRequest;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.repository.RoleRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;

    private String userToken;
    private User testUser;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role userRole = roleRepository.save(Role.builder().name(UserRole.CUSTOMER).build());
        testUser = User.builder()
                .firstName("Test")
                .lastName("Subject")
                .email("testsubject@rebike.com")
                .username("testsubject")
                .password(passwordEncoder.encode("oldPassword"))
                .roles(Set.of(userRole))
                .isEnabled(true)
                .isEmailVerified(true)
                .build();
        userRepository.save(testUser);
        userToken = jwtUtil.generateToken(testUser);
    }

    @Test
    void testChangePasswordSuccess() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest("oldPassword", "newPassword123", "newPassword123");

        mockMvc.perform(patch("/api/user/password")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        User updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertTrue(passwordEncoder.matches("newPassword123", updatedUser.getPassword()));
    }

    @Test
    void testUpdateProfileSuccess() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "profile.jpg", "image/jpeg", "image data".getBytes());

        mockMvc.perform(multipart("/api/user/profile").file(file)
                        .header("Authorization", "Bearer " + userToken)
                        .param("firstName", "UpdatedFirst")
                        .param("lastName", "UpdatedLast")
                        .param("phoneNumber", "081111111")
                        .with(req -> {
                            req.setMethod("PUT");
                            return req;
                        }))
                .andExpect(status().isOk());

        User updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertEquals("UpdatedFirst", updatedUser.getFirstName());
        assertEquals("081111111", updatedUser.getPhoneNumber());
        assertTrue(updatedUser.getPhotoUrl().contains("cloudinary"));
    }

    @Test
    void testUpdateExpoToken() throws Exception {
        Map<String, String> requestBody = Map.of("token", "expo-push-token-123");

        mockMvc.perform(put("/api/user/" + testUser.getId() + "/expo-token")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isOk());

        User updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertEquals("expo-push-token-123", updatedUser.getExpoPushToken());
    }
}