package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.dto.request.ChangePasswordRequest;
import com.doaibu.rebikeapi.dto.request.UpdateFcmTokenRequest;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.UserService;
import com.doaibu.rebikeapi.util.TokenHolder;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@WithMockUser(username = "testuser")
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean private UserService userService;
    @MockBean private TokenHolder tokenHolder;
    @MockBean private UserRepository userRepository;

    @Test
    void testChangePassword() throws Exception {
        when(tokenHolder.getUsername()).thenReturn("testuser");
        doNothing().when(userService).changePassword(anyString(), any(ChangePasswordRequest.class));

        mockMvc.perform(patch("/api/user/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ChangePasswordRequest("old", "new", "new"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password changed successfully"));
    }

    @Test
    void testUpdateProfile() throws Exception {
        doNothing().when(userService).updateProfile(anyString(), anyString(), anyString(), any());
        MockMultipartFile file = new MockMultipartFile("file", "test.jpg", "image/jpeg", "some-image".getBytes());

        mockMvc.perform(multipart("/api/user/profile")
                        .file(file)
                        .param("firstName", "Test")
                        .param("lastName", "User")
                        .param("phoneNumber", "12345")
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        }))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Profile updated successfully"));
    }

    @Test
    void testUpdateFcmToken() throws Exception {
        doNothing().when(userService).updateFcmToken(any(UpdateFcmTokenRequest.class));

        mockMvc.perform(put("/api/user/fcm-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateFcmTokenRequest("token"))))
                .andExpect(status().isOk());
    }

    @Test
    void testUpdateExpoToken() throws Exception {
        User user = new User();
        when(userRepository.findById(anyString())).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        mockMvc.perform(put("/api/user/1/expo-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("token", "expo-token"))))
                .andExpect(status().isOk());
    }
}