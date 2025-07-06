package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BikeStatus;
import com.doaibu.rebikeapi.dto.request.BikeRequest;
import com.doaibu.rebikeapi.dto.response.BikeDetailResponse;
import com.doaibu.rebikeapi.dto.response.BikeResponse;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.entity.Bike;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.BikeRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.BikeService;
import com.doaibu.rebikeapi.service.CloudinaryService;
import com.doaibu.rebikeapi.util.TokenHolder;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BikeServiceImpl implements BikeService {

    private final BikeRepository bikeRepository;
    private final UserRepository userRepository;
    private final CloudinaryService cloudinaryService;
    private final TokenHolder tokenHolder;

    private final long maxSize = 5 * 1024 * 1024;

    @Override
    @Transactional
    public BikeResponse addBike(BikeRequest request, MultipartFile file) {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("User not found."));

        if (partner.getPartnerDetail() == null || !partner.getPartnerDetail().isVerified()) {
            throw new CustomException.AuthorizationException("Your partner account is not verified. Please contact administrator.");
        }

        if (bikeRepository.findByPlateNumber(request.getPlateNumber()).isPresent()) {
            throw new CustomException.ConflictException("Plate number '" + request.getPlateNumber() + "' is already registered.");
        }

        if (file.getSize() > maxSize) {
            throw new CustomException.BadRequestException("File size exceeds 5MB limit.");
        }

        String fileName = file.getOriginalFilename();
        if (!fileName.endsWith(".jpg") && !fileName.endsWith(".jpeg") && !fileName.endsWith(".png")) {
            throw new CustomException.BadRequestException("Only JPG/PNG files are allowed.");
        }

        String url = cloudinaryService.uploadFile(file, "bikes");

        Bike bike = mapToBike(request);
        bike.setPartner(partner);
        bike.setStatus(BikeStatus.AVAILABLE);
        bike.setPhotoURL(url);
        bikeRepository.save(bike);
        return mapToBikeResponse(bike);
    }

    @Override
    public PagedResponse<BikeResponse> getAllBikes(Pageable pageable) {
        Page<Bike> bikePage = bikeRepository.findAll(pageable);
        List<BikeResponse> bikeResponses = bikePage.getContent().stream()
                .map(this::mapToBikeResponse)
                .collect(Collectors.toList());
        return PagedResponse.<BikeResponse>builder()
                .data(bikeResponses)
                .page(bikePage.getNumber())
                .size(bikePage.getSize())
                .totalElements(bikePage.getTotalElements())
                .totalPages(bikePage.getTotalPages())
                .build();
    }

    @Override
    public PagedResponse<BikeResponse> getAllMyBikes(Pageable pageable) {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("User not found."));
        if (!partner.getPartnerDetail().isVerified()) {
            throw new CustomException.AuthorizationException("Your partner account is not verified. Please contact administrator.");
        }

        Page<Bike> bikePage = bikeRepository.findByPartner(partner, pageable);
        List<BikeResponse> bikeResponses = bikePage.getContent().stream()
                .map(this::mapToBikeResponse)
                .collect(Collectors.toList());
        return PagedResponse.<BikeResponse>builder()
                .data(bikeResponses)
                .page(bikePage.getNumber())
                .size(bikePage.getSize())
                .totalElements(bikePage.getTotalElements())
                .totalPages(bikePage.getTotalPages())
                .build();
    }

    @Override
    public BikeDetailResponse getBikeById(String id) {
        Bike bike = bikeRepository.findById(id)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Bike not found."));
        return mapToBikeDetailResponse(bike);
    }

    @Override
    @Transactional
    public BikeResponse updateBike(String id, BikeRequest request) {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));
        Bike bike = bikeRepository.findById(id)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Bike not found."));

        if (!Objects.equals(bike.getPartner().getId(), partner.getId())) {
            throw new CustomException.AuthorizationException("You are not authorized to modify this bike.");
        }

        bike.setName(request.getName());
        bike.setPhotoURL(request.getPhotoURL());
        bike.setBrand(request.getBrand());
        bike.setPlateNumber(request.getPlateNumber());
        bike.setYear(request.getYear());
        bike.setMachineCapacity(request.getMachineCapacity());
        bike.setTransmissionType(request.getTransmissionType());
        bike.setWeekdayPricePerDay(request.getWeekdayPricePerDay());
        bike.setWeekendPricePerDay(request.getWeekendPricePerDay());
        bikeRepository.save(bike);
        return mapToBikeResponse(bike);
    }

    @Override
    @Transactional
    public BikeResponse updateBikeStatus(String bikeId, BikeStatus status) {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));
        Bike bike = bikeRepository.findById(bikeId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Bike not found."));
        if (!Objects.equals(bike.getPartner().getId(), partner.getId())) {
            throw new CustomException.AuthorizationException("You are not authorized to modify this bike.");
        }

        bike.setStatus(status);
        bikeRepository.save(bike);
        return mapToBikeResponse(bike);
    }

    @Override
    @Transactional
    public void deleteBike(String id) {
        Bike bike = bikeRepository.findById(id)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Bike not found."));
        bikeRepository.delete(bike);
    }

    private Bike mapToBike(BikeRequest request) {
        return Bike.builder()
                .name(request.getName())
                .photoURL(request.getPhotoURL())
                .brand(request.getBrand())
                .plateNumber(request.getPlateNumber())
                .year(request.getYear())
                .machineCapacity(request.getMachineCapacity())
                .transmissionType(request.getTransmissionType())
                .weekdayPricePerDay(request.getWeekdayPricePerDay())
                .weekendPricePerDay(request.getWeekendPricePerDay())
                .build();
    }

    private BikeResponse mapToBikeResponse(Bike bike) {
        return BikeResponse.builder()
                .bikeID(bike.getId())
                .name(bike.getName())
                .year(bike.getYear())
                .transmissionType(bike.getTransmissionType())
                .machineCapacity(bike.getMachineCapacity())
                .photoURL(bike.getPhotoURL())
                .brand(bike.getBrand())
                .weekdayPricePerDay(bike.getWeekdayPricePerDay())
                .weekendPricePerDay(bike.getWeekendPricePerDay())
                .build();
    }

    private BikeDetailResponse mapToBikeDetailResponse(Bike bike) {
        return BikeDetailResponse.builder()
                .bikeID(bike.getId())
                .name(bike.getName())
                .photoURL(bike.getPhotoURL())
                .brand(bike.getBrand())
                .plateNumber(bike.getPlateNumber())
                .year(bike.getYear())
                .transmissionType(bike.getTransmissionType())
                .machineCapacity(bike.getMachineCapacity())
                .weekdayPricePerDay(bike.getWeekdayPricePerDay())
                .weekendPricePerDay(bike.getWeekendPricePerDay())
                .status(bike.getStatus())
                .usagePolicies(
                        bike.getUsagePolicies().stream()
                                .map(policy -> BikeDetailResponse.UsagePolicyResponse.builder()
                                        .policyID(policy.getId())
                                        .policyName(policy.getPolicyName())
                                        .description(policy.getDescription())
                                        .isPermitted(policy.isPermitted())
                                        .build())
                                .collect(Collectors.toSet()))
                .partner(BikeDetailResponse.PartnerInfo.builder()
                        .locationName(bike.getPartner().getPartnerDetail().getLocationName())
                        .isVerified(bike.getPartner().getPartnerDetail().isVerified())
                        .build())
                .build();
    }
}