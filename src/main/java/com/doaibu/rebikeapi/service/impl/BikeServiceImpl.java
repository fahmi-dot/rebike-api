package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BikeStatus;
import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.dto.request.BikeRequest;
import com.doaibu.rebikeapi.dto.response.BikeDetailResponse;
import com.doaibu.rebikeapi.dto.response.BikeResponse;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.entity.Bike;
import com.doaibu.rebikeapi.entity.Transaction;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.BikeRepository;
import com.doaibu.rebikeapi.repository.TransactionRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.BikeService;
import com.doaibu.rebikeapi.service.CloudinaryService;
import com.doaibu.rebikeapi.util.GeometryUtil;
import com.doaibu.rebikeapi.util.TokenHolder;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Point;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BikeServiceImpl implements BikeService {

    private final BikeRepository bikeRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final CloudinaryService cloudinaryService;
    private final TokenHolder tokenHolder;

    @Override
    public PagedResponse<BikeResponse> findNearbyBikes(double latitude, double longitude, double distanceInMeters, Pageable pageable) {
        Point userLocation = GeometryUtil.createPoint(latitude, longitude);
        if (userLocation == null) {
            throw new CustomException.BadRequestException("Latitude and longitude are required.");
        }

        Page<Bike> bikePage = bikeRepository.findAvailableBikesNearby(userLocation, distanceInMeters, pageable);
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
    @Transactional
    public BikeResponse addBike(String name, String plateNumber, String brand, int year, String machineCapacity, String transmissionType, BigDecimal weekdayPricePerDay, BigDecimal weekendPricePerDay, MultipartFile file) {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("User not found."));

        if (partner.getPartnerDetail() == null || !partner.getPartnerDetail().isVerified()) {
            throw new CustomException.AuthorizationException("Your partner account is not verified. Please contact administrator.");
        }

        if (bikeRepository.findByPlateNumber(plateNumber).isPresent()) {
            throw new CustomException.ConflictException("Plate number '" + plateNumber + "' is already registered.");
        }

        String fileName = file.getOriginalFilename();
        if (fileName == null || (!fileName.endsWith(".jpg") && !fileName.endsWith(".jpeg") && !fileName.endsWith(".png"))) {
            throw new CustomException.BadRequestException("Only JPG/PNG files are allowed.");
        }

        String url = cloudinaryService.uploadFile(file, "bikes");

        Bike bike = Bike.builder()
                .name(name)
                .plateNumber(plateNumber)
                .brand(brand)
                .year(year)
                .machineCapacity(machineCapacity)
                .transmissionType(transmissionType)
                .weekdayPricePerDay(weekdayPricePerDay)
                .weekendPricePerDay(weekendPricePerDay)
                .build();
        bike.setPartner(partner);
        bike.setStatus(BikeStatus.AVAILABLE);
        bike.setPhotoURL(url);
        bikeRepository.save(bike);
        return mapToBikeResponse(bike);
    }

    @Override
    public PagedResponse<BikeResponse> getAllBikes(Pageable pageable, String search, BigDecimal maxPrice, String transmissionType) {
        Specification<Bike> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(criteriaBuilder.equal(root.get("status"), BikeStatus.AVAILABLE));

            if (search != null && !search.isBlank()) {
                String searchPattern = "%" + search.toLowerCase() + "%";
                Predicate searchByName = criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), searchPattern);
                Predicate searchByBrand = criteriaBuilder.like(criteriaBuilder.lower(root.get("brand")), searchPattern);
                predicates.add(criteriaBuilder.or(searchByName, searchByBrand));
            }

            if (maxPrice != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("weekdayPricePerDay"), maxPrice));
            }

            if (transmissionType != null && !transmissionType.isBlank()) {
                predicates.add(criteriaBuilder.equal(criteriaBuilder.lower(root.get("transmissionType")), transmissionType.toLowerCase()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<Bike> bikePage = bikeRepository.findAll(spec, pageable);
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
    public PagedResponse<BikeResponse> getAllAvailableBikes(Pageable pageable) {
        Page<Bike> bikePage = bikeRepository.findAll(pageable);

        List<Bike> filteredAvailableBikes = bikePage.stream()
                .filter(bike -> bike.getStatus() == BikeStatus.AVAILABLE)
                .collect(Collectors.toList());

        Page<Bike> availableBikePage = new PageImpl<>(
                filteredAvailableBikes,
                pageable,
                bikePage.getTotalElements()
        );

        List<BikeResponse> bikeResponses = bikePage.getContent().stream()
                .map(this::mapToBikeResponse)
                .collect(Collectors.toList());

        return PagedResponse.<BikeResponse>builder()
                .data(bikeResponses)
                .page(availableBikePage.getNumber())
                .size(availableBikePage.getSize())
                .totalElements(availableBikePage.getTotalElements())
                .totalPages(availableBikePage.getTotalPages())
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

        if (!request.getPlateNumber().equalsIgnoreCase(bike.getPlateNumber())) {
            bikeRepository.findByPlateNumber(request.getPlateNumber()).ifPresent(existingBike -> {
                throw new CustomException.ConflictException("New plate number '" + request.getPlateNumber() + "' is already registered to another bike.");
            });
            bike.setPlateNumber(request.getPlateNumber());
        }

        bike.setName(request.getName());
        bike.setBrand(request.getName());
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

        Set<BookingStatus> bookingStatuses = transactionRepository.findAllByBike(bike).stream()
                .map(trx -> trx.getBookingStatus())
                .collect(Collectors.toSet());

        if (bookingStatuses.contains(BookingStatus.PENDING) ||
                bookingStatuses.contains(BookingStatus.CONFIRMED) ||
                bookingStatuses.contains(BookingStatus.IN_PROGRESS)) {
            throw new CustomException.BadRequestException("Bike cannot be deleted, because it is in transaction progress.");
        }

        List<Transaction> transactions = transactionRepository.findAllByBike(bike);
        transactions.forEach(trx -> trx.setBike(null));
        transactionRepository.saveAll(transactions);

        bikeRepository.delete(bike);
    }

    private BikeResponse mapToBikeResponse(Bike bike) {
        return BikeResponse.builder()
                .bikeID(bike.getId())
                .name(bike.getName())
                .plateNumber(bike.getPlateNumber())
                .year(bike.getYear())
                .transmissionType(bike.getTransmissionType())
                .machineCapacity(bike.getMachineCapacity())
                .photoURL(bike.getPhotoURL())
                .brand(bike.getBrand())
                .weekdayPricePerDay(bike.getWeekdayPricePerDay())
                .weekendPricePerDay(bike.getWeekendPricePerDay())
                .status(bike.getStatus())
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
                                        .build())
                                .collect(Collectors.toSet()))
                .partner(BikeDetailResponse.PartnerInfo.builder()
                        .partnerId(bike.getPartner().getPartnerDetail().getId())
                        .firstName(bike.getPartner().getFirstName())
                        .lastName(bike.getPartner().getLastName())
                        .latitude(bike.getPartner().getPartnerDetail().getLocation().getY())
                        .longitude(bike.getPartner().getPartnerDetail().getLocation().getX())
                        .isVerified(bike.getPartner().getPartnerDetail().isVerified())
                        .build())
                .build();
    }
}