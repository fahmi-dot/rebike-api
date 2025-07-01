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
            Set<Role> adminRole = new HashSet<>();
            adminRole.add(roleService.getOrCreate(UserRole.ADMIN));

            User adminUser = User.builder()
                    .firstName("Admin")
                    .lastName("Rebike")
                    .username("admin")
                    .email("admin@example.com")
                    .password(passwordEncoder.encode("password"))
                    .phoneNumber("081234567890")
                    .roles(adminRole)
                    .createdAt(LocalDateTime.now())
                    .isAccountNonExpired(true)
                    .isAccountNonLocked(true)
                    .isCredentialsNonExpired(true)
                    .isEnabled(true)
                    .build();
            userRepository.save(adminUser);
        }

        if (!userRepository.existsByEmail("mitra@example.com")) {
            Set<Role> partnerRole = new HashSet<>();
            partnerRole.add(roleService.getOrCreate(UserRole.PARTNER));

            User partnerUser = User.builder()
                    .firstName("Mitra")
                    .lastName("Satu")
                    .username("mitra")
                    .email("mitra@example.com")
                    .password(passwordEncoder.encode("password"))
                    .phoneNumber("089876543210")
                    .roles(partnerRole)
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

        if (!userRepository.existsByEmail("customer@example.com")) {
            Set<Role> customerRole = new HashSet<>();
            customerRole.add(roleService.getOrCreate(UserRole.CUSTOMER));

            User customerUser = User.builder()
                    .firstName("Customer")
                    .lastName("Satu")
                    .username("customer")
                    .email("customer@example.com")
                    .password(passwordEncoder.encode("password"))
                    .phoneNumber("089876543217")
                    .roles(customerRole)
                    .createdAt(LocalDateTime.now())
                    .isAccountNonExpired(true)
                    .isAccountNonLocked(true)
                    .isCredentialsNonExpired(true)
                    .isEnabled(true)
                    .build();

            userRepository.save(customerUser);
        }

        if (!userRepository.existsByEmail("iambaehaqi@gmail.com")) {
            Set<Role> partnerRole = new HashSet<>();
            partnerRole.add(roleService.getOrCreate(UserRole.PARTNER));

            User partnerUser = User.builder()
                    .firstName("Mitra")
                    .lastName("Satu")
                    .username("imam")
                    .email("iambaehaqi@gmail.com")
                    .password(passwordEncoder.encode("password"))
                    .phoneNumber("089876543210")
                    .roles(partnerRole)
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