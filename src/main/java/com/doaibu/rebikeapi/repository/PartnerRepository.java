package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.entity.Partner;
import com.doaibu.rebikeapi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PartnerRepository extends JpaRepository<Partner, String> {
    Optional<Partner> findByUser(User user);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Partner p SET p.isVerified = :isVerified WHERE p.id = :partnerId")
    void updateVerificationStatus(String partnerId, boolean isVerified);
}
