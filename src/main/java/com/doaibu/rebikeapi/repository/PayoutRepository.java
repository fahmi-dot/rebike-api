package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.constant.PayoutStatus;
import com.doaibu.rebikeapi.entity.Payout;
import com.doaibu.rebikeapi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PayoutRepository extends JpaRepository<Payout, String> {
    List<Payout> findByPartnerOrderByRequestedAtDesc(User partner);
    List<Payout> findAllByStatus(PayoutStatus status);
}