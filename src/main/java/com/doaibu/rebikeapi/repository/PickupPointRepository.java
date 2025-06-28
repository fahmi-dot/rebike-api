package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.entity.PickupPoint;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PickupPointRepository extends JpaRepository<PickupPoint, String> {

}
