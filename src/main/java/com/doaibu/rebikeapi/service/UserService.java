package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.request.ChangePasswordRequest;
import com.doaibu.rebikeapi.dto.request.LoginRequest;
import com.doaibu.rebikeapi.dto.request.RegisterCustomerRequest;
import com.doaibu.rebikeapi.dto.request.RegisterPartnerRequest;
import com.doaibu.rebikeapi.dto.response.AdminPartnerResponse;
import com.doaibu.rebikeapi.dto.response.LoginResponse;

import java.util.List;

public interface UserService {
    String registerCustomer(RegisterCustomerRequest registerCustomerRequest);

    String registerPartner(RegisterPartnerRequest registerPartnerRequest);

    LoginResponse login(LoginRequest loginRequest);

    void verifyPartner(String partnerId, boolean isVerified);

    List<AdminPartnerResponse> getAllPartners();

    AdminPartnerResponse getPartnerById(String partnerId);

    void changePassword(String username, ChangePasswordRequest request);
}