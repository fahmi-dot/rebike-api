package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.entity.SystemConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SystemConfigurationRepository extends JpaRepository<SystemConfiguration, String> {
}