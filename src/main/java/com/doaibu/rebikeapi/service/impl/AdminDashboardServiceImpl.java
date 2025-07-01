package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.response.DashboardSummaryResponse;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.repository.RoleRepository;
import com.doaibu.rebikeapi.repository.TransactionRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final RoleRepository roleRepository;
    private static final BigDecimal PLATFORM_FEE_PERCENTAGE = new BigDecimal("0.10");

    @Override
    public DashboardSummaryResponse getDashboardSummary() {
        Role partnerRole = roleRepository.findByName(UserRole.PARTNER)
                .orElseThrow(() -> new IllegalStateException("Partner role not found in database"));

        long totalUsers = userRepository.count();
        long totalPartners = userRepository.countByRolesContaining(partnerRole);
        long totalTransactions = transactionRepository.count();

        BigDecimal totalRevenue = transactionRepository.sumTotalCostByBookingStatus(BookingStatus.COMPLETED);
        BigDecimal platformRevenue = (totalRevenue != null) ? totalRevenue.multiply(PLATFORM_FEE_PERCENTAGE) : BigDecimal.ZERO;

        LocalDateTime now = LocalDateTime.now();
        List<String> labels = IntStream.range(0, 6)
                .mapToObj(i -> now.minusMonths(i).getMonth())
                .map(month -> month.getDisplayName(TextStyle.SHORT, new Locale("id", "ID")))
                .collect(Collectors.toList());
        java.util.Collections.reverse(labels);

        List<Long> userGrowthData = new ArrayList<>();
        List<Long> partnerGrowthData = new ArrayList<>();

        for (int i = 5; i >= 0; i--) {
            LocalDateTime startOfMonth = now.minusMonths(i).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime endOfMonth = startOfMonth.plusMonths(1).minusNanos(1);
            userGrowthData.add(userRepository.countNewUsersBetween(startOfMonth, endOfMonth));
            partnerGrowthData.add(userRepository.countNewUsersWithRoleBetween(partnerRole, startOfMonth, endOfMonth));
        }

        DashboardSummaryResponse.ChartData userGrowth = DashboardSummaryResponse.ChartData.builder()
                .labels(labels)
                .data(userGrowthData)
                .build();
        DashboardSummaryResponse.ChartData partnerGrowth = DashboardSummaryResponse.ChartData.builder()
                .labels(labels)
                .data(partnerGrowthData)
                .build();

        return DashboardSummaryResponse.builder()
                .totalUsers(totalUsers)
                .totalPartners(totalPartners)
                .totalTransactions(totalTransactions)
                .platformRevenue(platformRevenue)
                .userGrowth(userGrowth)
                .partnerGrowth(partnerGrowth)
                .build();
    }
}