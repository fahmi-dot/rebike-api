package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.dto.request.*;
import com.doaibu.rebikeapi.dto.response.LoginResponse;
import com.doaibu.rebikeapi.dto.response.RegisterResponse;
import com.doaibu.rebikeapi.service.AuthService;
import com.doaibu.rebikeapi.util.ResponseUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(Endpoint.AUTH)
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Value("${app.frontend-base-url}")
    private String feBaseUrl;

    @PostMapping("/oauth2/google")
    public ResponseEntity<?> loginWithGoogle(@Valid @RequestBody GoogleLoginRequest request) {
        LoginResponse response = authService.loginWithGoogle(request);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Login with Google successful.",
                response
        );
    }

    @PostMapping("/register/customer")
    public ResponseEntity<?> registerCustomer(@Valid @RequestBody RegisterCustomerRequest request) {
        RegisterResponse response = authService.registerCustomer(request);
        return ResponseUtil.response(
                HttpStatus.CREATED,
                "User registered as a Customer successfully.",
                response);
    }

    @PostMapping("/register/partner")
    public ResponseEntity<?> registerPartner(@Valid @RequestBody RegisterPartnerRequest request) {
        RegisterResponse response = authService.registerPartner(request);
        return ResponseUtil.response(
                HttpStatus.CREATED,
                "User registered as a Partner successfully.",
                response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Login successfully.",
                response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.processForgotPassword(request.getEmail(), feBaseUrl);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Password reset link has been sent to your email.",
                null);
    }

    @PostMapping("/reset-password-with-otp")
    public ResponseEntity<?> resetPasswordWithOtp(@Valid @RequestBody ResetPasswordWithOtpRequest request) {
        authService.resetPasswordWithOtp(request);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Password changed successfully.",
                null);
    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@Valid @RequestBody VerifyOtpRequest request) {
        authService.verifyEmailOtp(request.getEmail(), request.getOtp());
        return ResponseUtil.response(
                HttpStatus.OK,
                "Email verified successfully.",
                null);
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<?> resendOtp(@Valid @RequestBody ResendOtpRequest request) {
        authService.resendVerificationOtp(request.getEmail());
        return ResponseUtil.response(
                HttpStatus.OK,
                "OTP code resent successfully.",
                null);
    }
}