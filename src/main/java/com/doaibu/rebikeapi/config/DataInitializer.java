package com.doaibu.rebikeapi.config;

import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.entity.Partner;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.user.default-photo-url}")
    private String defaultPhotoUrl;

    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        log.info("[Rebike DataInitializer] Running minimal data seeding for development.");
        createInitialCoreUsers();
        log.info("[Rebike DataInitializer] Core user check complete.");
    }

    private Point createPoint(double lat, double lon) {
        return geometryFactory.createPoint(new Coordinate(lon, lat));
    }

    private void createInitialCoreUsers() {
        Role adminRole = roleService.getOrCreate(UserRole.ADMIN);
        Role partnerRole = roleService.getOrCreate(UserRole.PARTNER);
        Role customerRole = roleService.getOrCreate(UserRole.CUSTOMER);

        if (userRepository.findByEmail("admin@rebike.com").isEmpty()) {
            User admin = User.builder()
                    .firstName("Admin")
                    .lastName("Rebike")
                    .username("admin")
                    .email("admin@rebike.com")
                    .password(passwordEncoder.encode("password"))
                    .phoneNumber("081234567890")
                    .roles(Collections.singleton(adminRole))
                    .photoUrl(defaultPhotoUrl)
                    .createdAt(LocalDateTime.now())
                    .isAccountNonExpired(true)
                    .isAccountNonLocked(true)
                    .isCredentialsNonExpired(true)
                    .isEnabled(true)
                    .isEmailVerified(true)
                    .build();
            userRepository.save(admin);
            log.info("Created ADMIN user: admin@rebike.com | password: password");
        }

        if (userRepository.findByEmail("partner@rebike.com").isEmpty()) {
            User partnerUser = User.builder()
                    .firstName("Mitra")
                    .lastName("Utama")
                    .username("partner")
                    .email("partner@rebike.com")
                    .password(passwordEncoder.encode("password"))
                    .phoneNumber("089876543210")
                    .roles(Collections.singleton(partnerRole))
                    .photoUrl(defaultPhotoUrl)
                    .createdAt(LocalDateTime.now())
                    .isAccountNonExpired(true)
                    .isAccountNonLocked(true)
                    .isCredentialsNonExpired(true)
                    .isEnabled(true)
                    .isEmailVerified(true)
                    .build();

            Partner partnerDetails = Partner.builder()
                    .user(partnerUser)
                    .locationName("Rental Mitra Utama")
                    .bankAccountName("Mitra Utama")
                    .bankAccountNumber("1234567890")
                    .bankName("BCA")
                    .isVerified(true)
                    .isActive(true)
                    .location(createPoint(-7.9772, 112.6332)) // Example location
                    .build();
            partnerUser.setPartnerDetail(partnerDetails);

            userRepository.save(partnerUser);
            log.info("Created PARTNER user: partner@rebike.com | password: password");
        }

        if (userRepository.findByEmail("customer@rebike.com").isEmpty()) {
            User customer = User.builder()
                    .firstName("Pelanggan")
                    .lastName("Setia")
                    .username("customer")
                    .email("customer@rebike.com")
                    .password(passwordEncoder.encode("password"))
                    .phoneNumber("081122334455")
                    .roles(Collections.singleton(customerRole))
                    .photoUrl(defaultPhotoUrl)
                    .createdAt(LocalDateTime.now())
                    .isAccountNonExpired(true)
                    .isAccountNonLocked(true)
                    .isCredentialsNonExpired(true)
                    .isEnabled(true)
                    .isEmailVerified(true)
                    .build();
            userRepository.save(customer);
            log.info("Created CUSTOMER user: customer@rebike.com | password: password");
        }
    }
}