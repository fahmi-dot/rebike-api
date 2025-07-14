package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.request.PartnerDetailUpdateRequest;
import com.doaibu.rebikeapi.dto.request.PartnerUpdateRequest;
import com.doaibu.rebikeapi.dto.response.PartnerDetailResponse;

public interface PartnerService {
    void updatePartnerProfile(PartnerDetailUpdateRequest request);

    void activeInactiveProfile();

    PartnerDetailResponse getBankInformation();

    void updateBankInformation(PartnerUpdateRequest request);
}
