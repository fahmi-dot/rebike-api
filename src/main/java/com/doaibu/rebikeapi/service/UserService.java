package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.request.ChangePasswordRequest;
import com.doaibu.rebikeapi.dto.request.SuspendUserRequest;
import com.doaibu.rebikeapi.dto.request.UpdateFcmTokenRequest;
import com.doaibu.rebikeapi.dto.request.UpdateUserProfileRequest;
import com.doaibu.rebikeapi.dto.response.AdminPartnerResponse;
import com.doaibu.rebikeapi.dto.response.PartnerDetailResponse;
import com.doaibu.rebikeapi.dto.response.UserResponse;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

    PagedResponse<UserResponse> getAllUsers(Pageable pageable);

    UserResponse getUserByProp(String userProp);

    void updateUserStatus(String userId, boolean isEnabled);

    UserResponse getCustomerProfile(String userId);

    PartnerDetailResponse getPartnerProfile();

    PagedResponse<AdminPartnerResponse> getAllPartners(Pageable pageable);

    AdminPartnerResponse getPartnerByProp(String partnerProp);

    void updateProfile(String firstName, String lastName, String phoneNumber, MultipartFile file);

    void suspendUser(String userId, SuspendUserRequest request);

    void verifyPartner(String partnerId, boolean isVerified);

    void changePassword(String username, ChangePasswordRequest request);

    void updateFcmToken(UpdateFcmTokenRequest request);
}