package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.request.LoginRequest;
import com.doaibu.rebikeapi.dto.request.RegisterCustomerRequest;
import com.doaibu.rebikeapi.dto.request.RegisterPartnerRequest;
import com.doaibu.rebikeapi.dto.response.AdminPartnerResponse;
import com.doaibu.rebikeapi.dto.response.LoginResponse;
import com.doaibu.rebikeapi.dto.response.RegisterResponse;

import java.util.List;

public interface UserService {
    RegisterResponse registerCustomer(RegisterCustomerRequest request);

    RegisterResponse registerPartner(RegisterPartnerRequest request);

    LoginResponse login(LoginRequest request);

    void verifyPartner(String partnerId, boolean isVerified);

    List<AdminPartnerResponse> getAllPartners();
}
