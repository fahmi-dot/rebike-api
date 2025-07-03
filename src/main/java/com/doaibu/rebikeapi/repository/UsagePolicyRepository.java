package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.entity.UsagePolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsagePolicyRepository extends JpaRepository<UsagePolicy, String> {
}