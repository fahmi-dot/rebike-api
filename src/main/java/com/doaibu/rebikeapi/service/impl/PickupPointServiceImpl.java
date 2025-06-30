package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.dto.request.PickupPointRequest;
import com.doaibu.rebikeapi.dto.response.PickupPointResponse;
import com.doaibu.rebikeapi.entity.PickupPoint;
import com.doaibu.rebikeapi.repository.PickupPointRepository;
import com.doaibu.rebikeapi.service.PickupPointService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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

    @Override
    public PickupPointResponse createPickupPoint(PickupPointRequest request) {
        PickupPoint pickupPoint = PickupPoint.builder()
                .locationName(request.getLocationName())
                .address(request.getAddress())
                .build();
        pickupPointRepository.save(pickupPoint);
        return mapToPickupPointResponse(pickupPoint);
    }

    @Override
    public PickupPointResponse updatePickupPoint(String id, PickupPointRequest request) {
        PickupPoint pickupPoint = pickupPointRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pickup point not found"));

        pickupPoint.setLocationName(request.getLocationName());
        pickupPoint.setAddress(request.getAddress());
        pickupPointRepository.save(pickupPoint);

        return mapToPickupPointResponse(pickupPoint);
    }

    @Override
    public void deletePickupPoint(String id) {
        if (!pickupPointRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pickup point not found");
        }
        pickupPointRepository.deleteById(id);
    }

    public PickupPointResponse mapToPickupPointResponse(PickupPoint pickupPoint) {
        return PickupPointResponse.builder()
                .pickupPointID(pickupPoint.getId())
                .locationName(pickupPoint.getLocationName())
                .address(pickupPoint.getAddress())
                .build();
    }
}
