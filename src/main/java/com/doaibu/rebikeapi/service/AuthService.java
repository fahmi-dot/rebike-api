package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.request.*;
import com.doaibu.rebikeapi.dto.response.LoginResponse;
import com.doaibu.rebikeapi.dto.response.RegisterResponse;
import com.doaibu.rebikeapi.entity.User;

public interface AuthService {

    RegisterResponse registerCustomer(RegisterCustomerRequest request);

    RegisterResponse registerPartner(RegisterPartnerRequest request);

    RegisterResponse registerAdmin(RegisterCustomerRequest request);

    void verifyEmailOtp(String email, String otp);

    void resendVerificationOtp(String email);

    LoginResponse login(LoginRequest request);

    LoginResponse loginWithGoogle(GoogleLoginRequest request);

    void processForgotPassword(String email, String feBaseUrl);

    void resetPasswordWithOtp(ResetPasswordWithOtpRequest request);

    User processOAuthPostLogin(String email, String name);
}