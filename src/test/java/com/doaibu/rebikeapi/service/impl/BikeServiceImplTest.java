
package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BikeStatus;
import com.doaibu.rebikeapi.dto.response.BikeDetailResponse;
import com.doaibu.rebikeapi.entity.Bike;
import com.doaibu.rebikeapi.entity.Partner;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.BikeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BikeServiceImplTest {

    @Mock
    private BikeRepository bikeRepository;

    @InjectMocks
    private BikeServiceImpl bikeService;

    private Bike bike;
    private User user;
    private Partner partner;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId("user1");

        partner = new Partner();
        partner.setId("partner1");
        partner.setUser(user);
        partner.setVerified(true);
        GeometryFactory geometryFactory = new GeometryFactory();
        Point location = geometryFactory.createPoint(new Coordinate(106.816666, -6.200000));
        partner.setLocation(location);

        user.setPartnerDetail(partner);

        bike = new Bike();
        bike.setId("bike1");
        bike.setName("Test Bike");
        bike.setPlateNumber("B 1234 ABC");
        bike.setBrand("Test Brand");
        bike.setYear(2023);
        bike.setMachineCapacity("155cc");
        bike.setTransmissionType("Automatic");
        bike.setWeekdayPricePerDay(new BigDecimal("100000"));
        bike.setWeekendPricePerDay(new BigDecimal("120000"));
        bike.setStatus(BikeStatus.AVAILABLE);
        bike.setPhotoURL("http://example.com/bike.jpg");
        bike.setPartner(user);
        bike.setUsagePolicies(new HashSet<>());
    }

    @Test
    void testGetBikeById_Success() {
        when(bikeRepository.findById("bike1")).thenReturn(Optional.of(bike));

        BikeDetailResponse response = bikeService.getBikeById("bike1");

        assertNotNull(response);
        assertEquals("bike1", response.getBikeID());
        assertEquals("Test Bike", response.getName());
    }

    @Test
    void testGetBikeById_NotFound() {
        when(bikeRepository.findById("bike2")).thenReturn(Optional.empty());

        assertThrows(CustomException.ResourceNotFoundException.class, () -> {
            bikeService.getBikeById("bike2");
        });
    }
}
