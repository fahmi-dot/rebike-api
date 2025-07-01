package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.request.ChangePasswordRequest;
import com.doaibu.rebikeapi.dto.request.LoginRequest;
import com.doaibu.rebikeapi.dto.request.RegisterCustomerRequest;
import com.doaibu.rebikeapi.dto.request.RegisterPartnerRequest;
import com.doaibu.rebikeapi.dto.response.AdminPartnerResponse;
import com.doaibu.rebikeapi.dto.response.LoginResponse;
import com.doaibu.rebikeapi.dto.response.RegisterResponse;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;

public interface UserService {
    RegisterResponse registerCustomer(RegisterCustomerRequest request);

    RegisterResponse registerPartner(RegisterPartnerRequest request);

    LoginResponse login(LoginRequest request);

    void verifyPartner(String partnerId, boolean isVerified);

    AdminPartnerResponse getPartnerById(String partnerId);

    void changePassword(String username, ChangePasswordRequest request);

    void processForgotPassword(String email, String feBaseUrl);

    void resetPassword(String token, String newPassword);

    PagedResponse<AdminPartnerResponse> getAllPartners(int page, int limit);

    void verifyEmailOtp(String email, String otp);

    void resendVerificationOtp(String email);
}
