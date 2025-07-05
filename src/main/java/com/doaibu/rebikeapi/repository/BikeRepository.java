package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.entity.Bike;
import com.doaibu.rebikeapi.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BikeRepository extends JpaRepository<Bike, String> {
    Page<Bike> findByPartner(User partner, Pageable pageable);
    Optional<Bike> findByPlateNumber(String plateNumber);
}
