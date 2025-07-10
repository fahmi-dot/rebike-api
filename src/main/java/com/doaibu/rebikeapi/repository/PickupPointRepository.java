package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.entity.PickupPoint;
import com.doaibu.rebikeapi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PickupPointRepository extends JpaRepository<PickupPoint, String> {
    List<PickupPoint> findByPartner(User partner);
}