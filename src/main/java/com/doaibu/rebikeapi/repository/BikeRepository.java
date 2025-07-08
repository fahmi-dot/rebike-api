package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.entity.Bike;
import com.doaibu.rebikeapi.entity.User;
import org.locationtech.jts.geom.Point;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BikeRepository extends JpaRepository<Bike, String>, JpaSpecificationExecutor<Bike> {
    Page<Bike> findByPartner(User partner, Pageable pageable);
    Optional<Bike> findByPlateNumber(String plateNumber);

    @Query(value = "SELECT b.* FROM mst_bike b " +
            "JOIN mst_user u ON b.partner_id = u.id " +
            "JOIN mst_partner p ON u.id = p.id " +
            "WHERE b.status = 'AVAILABLE' " +
            "AND ST_DWithin(p.location, CAST(:userLocation AS geography), :distanceInMeters)",
            countQuery = "SELECT count(b.id) FROM mst_bike b " +
                    "JOIN mst_user u ON b.partner_id = u.id " +
                    "JOIN mst_partner p ON u.id = p.id " +
                    "WHERE b.status = 'AVAILABLE' " +
                    "AND ST_DWithin(p.location, CAST(:userLocation AS geography), :distanceInMeters)",
            nativeQuery = true)
    Page<Bike> findAvailableBikesNearby(@Param("userLocation") Point userLocation,
                                        @Param("distanceInMeters") double distanceInMeters,
                                        Pageable pageable);
}