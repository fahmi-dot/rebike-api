package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.request.*;
import com.doaibu.rebikeapi.dto.response.LoginResponse;
import com.doaibu.rebikeapi.dto.response.RegisterResponse;
import com.doaibu.rebikeapi.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testLoginWithGoogle() throws Exception {
        GoogleLoginRequest request = new GoogleLoginRequest("google-token");
        LoginResponse response = new LoginResponse(Set.of(UserRole.CUSTOMER), "dummy-token");
        when(authService.loginWithGoogle(any(GoogleLoginRequest.class))).thenReturn(response);

        mockMvc.perform(post(Endpoint.AUTH + "/oauth2/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login with Google successful."));
    }

    @Test
    void testRegisterCustomer() throws Exception {
        RegisterCustomerRequest request = new RegisterCustomerRequest("test", "user", "test user","test@example.com", "password", "1234567890");
        RegisterResponse response = new RegisterResponse("1", "test@example.com");
        when(authService.registerCustomer(any(RegisterCustomerRequest.class))).thenReturn(response);

        mockMvc.perform(post(Endpoint.AUTH + "/register/customer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("User registered as a Customer successfully."));
    }

    @Test
    void testRegisterPartner() throws Exception {
        RegisterPartnerRequest request = new RegisterPartnerRequest();
        RegisterResponse response = new RegisterResponse("1", "partner@example.com");
        when(authService.registerPartner(any(RegisterPartnerRequest.class))).thenReturn(response);

        mockMvc.perform(post(Endpoint.AUTH + "/register/partner")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("User registered as a Partner successfully."));
    }

    @Test
    void testLogin_Success() throws Exception {
        LoginRequest loginRequest = new LoginRequest("test@example.com", "password");
        LoginResponse loginResponse = new LoginResponse(Set.of(UserRole.CUSTOMER), "dummy-refresh-token");
        when(authService.login(any(LoginRequest.class))).thenReturn(loginResponse);

        mockMvc.perform(post(Endpoint.AUTH + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login successfully."));
    }

    @Test
    void testForgotPassword() throws Exception {
        ForgotPasswordRequest request = new ForgotPasswordRequest("test@example.com");
        doNothing().when(authService).processForgotPassword(anyString(), anyString());

        mockMvc.perform(post(Endpoint.AUTH + "/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password reset link has been sent to your email."));
    }

    @Test
    void testResetPasswordWithOtp() throws Exception {
        ResetPasswordWithOtpRequest request = new ResetPasswordWithOtpRequest("test@example.com", "123456", "newPassword");
        doNothing().when(authService).resetPasswordWithOtp(any(ResetPasswordWithOtpRequest.class));

        mockMvc.perform(post(Endpoint.AUTH + "/reset-password-with-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password changed successfully."));
    }

    @Test
    void testVerifyEmail() throws Exception {
        VerifyOtpRequest request = new VerifyOtpRequest("test@example.com", "123456");
        doNothing().when(authService).verifyEmailOtp(anyString(), anyString());

        mockMvc.perform(post(Endpoint.AUTH + "/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Email verified successfully."));
    }

    @Test
    void testResendOtp() throws Exception {
        ResendOtpRequest request = new ResendOtpRequest("test@example.com");
        doNothing().when(authService).resendVerificationOtp(anyString());

        mockMvc.perform(post(Endpoint.AUTH + "/resend-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("OTP code resent successfully."));
    }
}