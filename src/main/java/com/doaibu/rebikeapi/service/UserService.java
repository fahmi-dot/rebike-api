package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.request.*;
import com.doaibu.rebikeapi.dto.response.AdminPartnerResponse;
import com.doaibu.rebikeapi.dto.response.LoginResponse;
import com.doaibu.rebikeapi.dto.response.RegisterResponse;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.entity.User;

public interface UserService {
    RegisterResponse registerCustomer(RegisterCustomerRequest request);

    RegisterResponse registerPartner(RegisterPartnerRequest request);

    LoginResponse login(LoginRequest request);

    void verifyPartner(String partnerId, boolean isVerified);

    AdminPartnerResponse getPartnerById(String partnerId);

    void changePassword(String username, ChangePasswordRequest request);

    void processForgotPassword(String email, String feBaseUrl);

    PagedResponse<AdminPartnerResponse> getAllPartners(int page, int limit);

    void verifyEmailOtp(String email, String otp);

    void resendVerificationOtp(String email);

    void resetPasswordWithOtp(ResetPasswordWithOtpRequest request);

    User processOAuthPostLogin(String email, String name);
}
