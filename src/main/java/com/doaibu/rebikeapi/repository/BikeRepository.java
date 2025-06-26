package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.entity.Bike;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BikeRepository extends JpaRepository<Bike, String> {

}
