package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.dto.response.PickupPointResponse;
import com.doaibu.rebikeapi.entity.PickupPoint;
import com.doaibu.rebikeapi.repository.PickupPointRepository;
import com.doaibu.rebikeapi.service.PickupPointService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PickupPointServiceImpl implements PickupPointService {

    private final PickupPointRepository pickupPointRepository;

    @Override
    public List<PickupPointResponse> getAllPickupPoints() {
        return pickupPointRepository.findAll().stream()
                .map(this::mapToPickupPointResponse)
                .collect(Collectors.toList());
    }

    public PickupPointResponse mapToPickupPointResponse(PickupPoint pickupPoint) {
        return PickupPointResponse.builder()
                .pickupPointID(pickupPoint.getId())
                .locationName(pickupPoint.getLocationName())
                .address(pickupPoint.getAddress())
                .build();
    }
}
