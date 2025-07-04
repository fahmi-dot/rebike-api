package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.request.*;
import com.doaibu.rebikeapi.dto.response.AdminPartnerResponse;
import com.doaibu.rebikeapi.dto.response.LoginResponse;
import com.doaibu.rebikeapi.dto.response.RegisterResponse;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {
    RegisterResponse registerCustomer(RegisterCustomerRequest request);

    RegisterResponse registerPartner(RegisterPartnerRequest request);

    void verifyEmailOtp(String email, String otp);

    void resendVerificationOtp(String email);

    LoginResponse login(LoginRequest request);

    PagedResponse<AdminPartnerResponse> getAllPartners(Pageable pageable);

    AdminPartnerResponse getPartnerById(String partnerId);

    void updateProfile(UpdateUserProfileRequest reques, MultipartFile file);

    void verifyPartner(String partnerId);

    void processForgotPassword(String email, String feBaseUrl);

    void resetPasswordWithOtp(ResetPasswordWithOtpRequest request);

    void changePassword(String username, ChangePasswordRequest request);

    User processOAuthPostLogin(String email, String name);

    void updateFcmToken(UpdateFcmTokenRequest request);
}
