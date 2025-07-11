package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.entity.PlatformPayout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;

@Repository
public interface PlatformPayoutRepository extends JpaRepository<PlatformPayout, String> {

    @Query("SELECT SUM(p.amount) FROM PlatformPayout p")
    BigDecimal sumTotalPayouts();
}