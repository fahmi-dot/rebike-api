package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.dto.response.BusinessRecommendationResponse;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.BusinessInsightService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BusinessInsightServiceImpl implements BusinessInsightService {

    private final UserRepository userRepository;

    @Override
    public List<BusinessRecommendationResponse> generateRecommendations() {
        List<BusinessRecommendationResponse> recommendations = new ArrayList<>();

        long thisMonthUsers = userRepository.countNewUsersBetween(
                LocalDateTime.now().withDayOfMonth(1).toLocalDate().atStartOfDay(),
                LocalDateTime.now()
        );
        long lastMonthUsers = userRepository.countNewUsersBetween(
                LocalDateTime.now().minusMonths(1).withDayOfMonth(1).toLocalDate().atStartOfDay(),
                LocalDateTime.now().withDayOfMonth(1).toLocalDate().atStartOfDay().minusNanos(1)
        );

        if (lastMonthUsers > 0 && ((double)thisMonthUsers / lastMonthUsers) < 0.85) { // Pertumbuhan < 85% (turun > 15%)
            recommendations.add(BusinessRecommendationResponse.builder()
                    .recommendation("Lakukan promosi untuk pengguna baru.")
                    .reason("Pertumbuhan pengguna baru bulan ini melambat signifikan dibandingkan bulan lalu.")
                    .severity("HIGH")
                    .build());
        }

        if(recommendations.isEmpty()){
            recommendations.add(BusinessRecommendationResponse.builder()
                    .recommendation("Semua metrik terlihat baik.")
                    .reason("Tidak ada anomali negatif yang terdeteksi pada metrik utama.")
                    .severity("LOW")
                    .build());
        }

        return recommendations;
    }
}