package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.dto.request.PickupPointRequest;
import com.doaibu.rebikeapi.dto.response.PickupPointResponse;
import com.doaibu.rebikeapi.entity.PickupPoint;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.PickupPointRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.PickupPointService;
import com.doaibu.rebikeapi.util.TokenHolder;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PickupPointServiceImpl implements PickupPointService {

    private final PickupPointRepository pickupPointRepository;
    private final UserRepository userRepository;
    private final TokenHolder tokenHolder;

    private Point createPoint(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            return null;
        }
        GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
        return geometryFactory.createPoint(new Coordinate(longitude, latitude));
    }

    @Override
    public PickupPointResponse createPickupPoint(PickupPointRequest request) {
        PickupPoint pickupPoint = PickupPoint.builder()
                .locationName(request.getLocationName())
                .address(request.getAddress())
                .location(createPoint(request.getLatitude(), request.getLongitude()))
                .build();
        pickupPointRepository.save(pickupPoint);
        return mapToPickupPointResponse(pickupPoint);
    }

    @Override
    public List<PickupPointResponse> getAllPickupPoints() {
        return pickupPointRepository.findAll().stream()
                .map(this::mapToPickupPointResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PickupPointResponse updatePickupPoint(String id, PickupPointRequest request) {
        PickupPoint pickupPoint = pickupPointRepository.findById(id)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Pickup point not found."));
        pickupPoint.setLocationName(request.getLocationName());
        pickupPoint.setAddress(request.getAddress());
        pickupPointRepository.save(pickupPoint);
        return mapToPickupPointResponse(pickupPoint);
    }

    @Override
    public void deletePickupPoint(String id) {
        if (!pickupPointRepository.existsById(id)) {
            throw new CustomException.ResourceNotFoundException("Pickup point not found.");
        }
        pickupPointRepository.deleteById(id);
    }

    @Override
    public PickupPointResponse createPartnerPickupPoint(PickupPointRequest request) {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));

        Point point = createPoint(request.getLatitude(), request.getLongitude());
        if (point == null) {
            throw new CustomException.BadRequestException("Coordinates are required.");
        }

        PickupPoint pickupPoint = PickupPoint.builder()
                .locationName(request.getLocationName())
                .address(request.getAddress())
                .location(point)
                .partner(partner)
                .build();
        pickupPointRepository.save(pickupPoint);
        return mapToPickupPointResponse(pickupPoint);
    }

    @Override
    public List<PickupPointResponse> getPickupPointsForPartner() {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));

        return pickupPointRepository.findByPartner(partner).stream()
                .map(this::mapToPickupPointResponse)
                .collect(Collectors.toList());
    }

    public PickupPointResponse mapToPickupPointResponse(PickupPoint pickupPoint) {
        return PickupPointResponse.builder()
                .pickupPointID(pickupPoint.getId())
                .locationName(pickupPoint.getLocationName())
                .address(pickupPoint.getAddress())
                .latitude(pickupPoint.getLocation().getY())
                .longitude(pickupPoint.getLocation().getX())
                .build();
    }
}