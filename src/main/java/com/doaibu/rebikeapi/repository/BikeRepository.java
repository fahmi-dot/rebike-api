package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.entity.Bike;
import com.doaibu.rebikeapi.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BikeRepository extends JpaRepository<Bike, String> {

    Page<Bike> findByPartner(User partner, Pageable pageable);

    Page<Bike> findByPartner_PartnerDetail_IsVerified(boolean isVerified, Pageable pageable);

}
