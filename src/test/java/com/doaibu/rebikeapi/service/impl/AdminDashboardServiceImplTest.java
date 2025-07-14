
package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.response.DashboardSummaryResponse;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.repository.RoleRepository;
import com.doaibu.rebikeapi.repository.TransactionRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminDashboardServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private AdminDashboardServiceImpl adminDashboardService;

    private Role partnerRole;

    @BeforeEach
    void setUp() {
        partnerRole = new Role();
        partnerRole.setName(UserRole.PARTNER);
    }

    @Test
    void testGetDashboardSummary() {
        when(roleRepository.findByName(UserRole.PARTNER)).thenReturn(Optional.of(partnerRole));
        when(userRepository.count()).thenReturn(100L);
        when(userRepository.countByRolesContaining(partnerRole)).thenReturn(20L);
        when(transactionRepository.count()).thenReturn(500L);
        when(transactionRepository.sumTotalCostByBookingStatus(BookingStatus.COMPLETED)).thenReturn(new BigDecimal("10000000"));
        when(userRepository.countNewUsersBetween(any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(10L);
        when(userRepository.countNewUsersWithRoleBetween(any(Role.class), any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(2L);

        DashboardSummaryResponse response = adminDashboardService.getDashboardSummary();

        assertNotNull(response);
        assertEquals(100L, response.getTotalUsers());
        assertEquals(20L, response.getTotalPartners());
        assertEquals(500L, response.getTotalTransactions());
        assertEquals(new BigDecimal("1000000.00"), response.getPlatformRevenue());
        assertNotNull(response.getUserGrowth());
        assertNotNull(response.getPartnerGrowth());
        assertEquals(6, response.getUserGrowth().getLabels().size());
        assertEquals(6, response.getUserGrowth().getData().size());
    }
}
