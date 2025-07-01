package com.doaibu.rebikeapi.config;

import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.entity.Partner;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (!userRepository.existsByEmail("admin@example.com")) {
            Role adminRole = roleService.getOrCreate(UserRole.ADMIN);
            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(adminRole);

            User adminUser = User.builder()
                    .firstName("Admin")
                    .lastName("Rebike")
                    .username("admin")
                    .email("admin@example.com")
                    .password(passwordEncoder.encode("password"))
                    .phoneNumber("081234567890")
                    .roles(adminRoles)
                    .createdAt(LocalDateTime.now())
                    .isAccountNonExpired(true)
                    .isAccountNonLocked(true)
                    .isCredentialsNonExpired(true)
                    .isEnabled(true)
                    .build();
            userRepository.save(adminUser);
        }

        if (!userRepository.existsByEmail("mitra@example.com")) {
            Role partnerRole = roleService.getOrCreate(UserRole.PARTNER);
            Set<Role> partnerRoles = new HashSet<>();
            partnerRoles.add(partnerRole);

            User partnerUser = User.builder()
                    .firstName("Mitra")
                    .lastName("Satu")
                    .username("mitra")
                    .email("mitra@example.com")
                    .password(passwordEncoder.encode("password"))
                    .phoneNumber("089876543210")
                    .roles(partnerRoles)
                    .createdAt(LocalDateTime.now())
                    .isAccountNonExpired(true)
                    .isAccountNonLocked(true)
                    .isCredentialsNonExpired(true)
                    .isEnabled(true)
                    .build();

            Partner partner = Partner.builder()
                    .user(partnerUser)
                    .locationName("Rental Barokah")
                    .bankAccountName("Mitra Satu")
                    .bankAccountNumber("1234567890")
                    .bankName("BCA")
                    .isVerified(true)
                    .build();

            partnerUser.setPartnerDetail(partner);
            userRepository.save(partnerUser);
        }

        if (!userRepository.existsByEmail("iambaehaqi@gmail.com")) {
            Role partnerRole = roleService.getOrCreate(UserRole.PARTNER);
            Set<Role> partnerRoles = new HashSet<>();
            partnerRoles.add(partnerRole);

            User partnerUser = User.builder()
                    .firstName("Mitra")
                    .lastName("Satu")
                    .username("imam")
                    .email("iambaehaqi@gmail.com")
                    .password(passwordEncoder.encode("password"))
                    .phoneNumber("089876543210")
                    .roles(partnerRoles)
                    .createdAt(LocalDateTime.now())
                    .isAccountNonExpired(true)
                    .isAccountNonLocked(true)
                    .isCredentialsNonExpired(true)
                    .isEnabled(true)
                    .build();

            Partner partner = Partner.builder()
                    .user(partnerUser)
                    .locationName("Rental Barokah")
                    .bankAccountName("Mitra Satu")
                    .bankAccountNumber("1234567890")
                    .bankName("BCA")
                    .isVerified(true)
                    .build();

            partnerUser.setPartnerDetail(partner);
            userRepository.save(partnerUser);
        }
    }
}