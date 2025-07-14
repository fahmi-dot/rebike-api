package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.dto.request.PartnerDetailUpdateRequest;
import com.doaibu.rebikeapi.dto.request.PartnerUpdateRequest;
import com.doaibu.rebikeapi.dto.response.PartnerDetailResponse;
import com.doaibu.rebikeapi.entity.Partner;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.PartnerRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.PartnerService;
import com.doaibu.rebikeapi.util.GeometryUtil;
import com.doaibu.rebikeapi.util.TokenHolder;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PartnerServiceImpl implements PartnerService {

    private final PartnerRepository partnerRepository;
    private final UserRepository userRepository;
    private final TokenHolder tokenHolder;

    @Override
    public void updatePartnerProfile(PartnerDetailUpdateRequest request) {
        String username = tokenHolder.getUsername();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("User not found."));

        Partner partner = user.getPartnerDetail();
        if (partner == null) {
            throw new CustomException.ResourceNotFoundException("Partner details not found for the authenticated user.");
        }

        if (request.getLocationName() != null && !request.getLocationName().isBlank()) {
            partner.setLocationName(request.getLocationName());
        }

        if (request.getLatitude() != null && request.getLongitude() != null) {
            Point newLocation = GeometryUtil.createPoint(request.getLatitude(), request.getLongitude());
            partner.setLocation(newLocation);
        }

        partner.setLocationName(request.getLocationName());
        partnerRepository.save(partner);
    }

    @Override
    public void activeInactiveProfile() {
        String username = tokenHolder.getUsername();
        Optional<User> userOptional = userRepository.findByUsername(username);

        if (userOptional.isPresent()) {
            Partner partner = userOptional.get().getPartnerDetail();

            partner.setActive(!partner.isActive());
            partnerRepository.save(partner);
        } else {
            throw new CustomException.ResourceNotFoundException("User not found.");
        }
    }

    @Override
    public PartnerDetailResponse getBankInformation() {
        String username = tokenHolder.getUsername();
        Optional<User> userOptional = userRepository.findByUsername(username);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            Optional<Partner> partnerOptional = partnerRepository.findByUser(user);

            if (partnerOptional.isPresent()) {
                Partner partner = partnerOptional.get();

                return PartnerDetailResponse.builder()
                        .bankName(partner.getBankName())
                        .bankAccountName(partner.getBankAccountName())
                        .bankAccountNumber(partner.getBankAccountNumber())
                        .isVerified(partner.isVerified())
                        .build();
            } else {
                throw new CustomException.ResourceNotFoundException("Partner not found for the authenticated user.");
            }
        } else {
            throw new CustomException.ResourceNotFoundException("User not found.");
        }
    }

    @Override
    public void updateBankInformation(PartnerUpdateRequest request) {
        String username = tokenHolder.getUsername();
        Optional<User> userOptional = userRepository.findByUsername(username);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            Optional<Partner> partnerOptional = partnerRepository.findByUser(user);

            if (partnerOptional.isPresent()) {
                Partner partner = partnerOptional.get();
                
                partner.setBankName(request.getBankName());
                partner.setBankAccountName(request.getBankAccountName());
                partner.setBankAccountNumber(request.getBankAccountNumber());
                partnerRepository.save(partner);
            } else {
                throw new CustomException.ResourceNotFoundException("Partner not found for the authenticated user.");
            }
        } else {
            throw new CustomException.ResourceNotFoundException("User not found.");
        }
    }
}
