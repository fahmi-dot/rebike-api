package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.entity.UsagePolicy;
import com.doaibu.rebikeapi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UsagePolicyRepository extends JpaRepository<UsagePolicy, String> {

    @Query("SELECT COUNT(b) FROM Bike b WHERE :policy MEMBER OF b.usagePolicies")
    long countBikesByPolicy(@Param("policy") UsagePolicy policy);

    List<UsagePolicy> findByPartner(User partner);
}