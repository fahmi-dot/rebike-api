package com.doaibu.rebikeapi.config;

import com.doaibu.rebikeapi.constant.BikeStatus;
import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.entity.*;
import com.doaibu.rebikeapi.repository.BikeRepository;
import com.doaibu.rebikeapi.repository.UsagePolicyRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final BikeRepository bikeRepository;
    private final UsagePolicyRepository usagePolicyRepository;

    private final String defaultPhotoUrl = "https://res.cloudinary.com/dpqk0grzl/image/upload/default-photo-profile_pqodkq.png";

    @Override
    public void run(String... args) throws Exception {
        createInitialUsers();
        createInitialBikes();
    }

    private void createInitialUsers() {
        if (!userRepository.existsByEmail("admin@example.com")) {
            String rawPassword = "passadmin";
            Set<Role> adminRole = new HashSet<>();
            adminRole.add(roleService.getOrCreate(UserRole.ADMIN));

            User adminUser = User.builder()
                    .firstName("Admin").lastName("Rebike").username("admin")
                    .email("admin@example.com").password(passwordEncoder.encode(rawPassword))
                    .phoneNumber("081234567890").roles(adminRole).photoUrl(defaultPhotoUrl)
                    .createdAt(LocalDateTime.now()).isAccountNonExpired(true).isAccountNonLocked(true)
                    .isCredentialsNonExpired(true).isEnabled(true).isEmailVerified(true)
                    .build();
            userRepository.save(adminUser);
            System.out.println("[Rebike Initializer] Created ADMIN: admin@example.com | password: " + rawPassword);
        }

        if (!userRepository.existsByEmail("mitra1@example.com")) {
            String rawPassword = "passmitra1";
            Set<Role> partnerRole = new HashSet<>();
            partnerRole.add(roleService.getOrCreate(UserRole.PARTNER));

            User partnerUser = User.builder()
                    .firstName("Mitra").lastName("Satu").username("mitra1")
                    .email("mitra1@example.com").password(passwordEncoder.encode(rawPassword))
                    .phoneNumber("089876543210").roles(partnerRole).photoUrl(defaultPhotoUrl)
                    .createdAt(LocalDateTime.now()).isAccountNonExpired(true).isAccountNonLocked(true)
                    .isCredentialsNonExpired(true).isEnabled(true).isEmailVerified(true)
                    .build();
            Partner partner = Partner.builder()
                    .user(partnerUser).locationName("Rental Barokah Jaya")
                    .bankAccountName("Mitra Satu").bankAccountNumber("1234567890")
                    .bankName("BCA").isVerified(true).build();
            partnerUser.setPartnerDetail(partner);
            userRepository.save(partnerUser);
            System.out.println("[Rebike Initializer] Created PARTNER: mitra1@example.com | password: " + rawPassword);
        }

        if (!userRepository.existsByEmail("mitra2@example.com")) {
            String rawPassword = "passmitra2";
            Set<Role> partnerRole = new HashSet<>();
            partnerRole.add(roleService.getOrCreate(UserRole.PARTNER));

            User partnerUser = User.builder()
                    .firstName("Imam").lastName("Baehaqi").username("iambaehaqi")
                    .email("mitra2@example.com").password(passwordEncoder.encode(rawPassword))
                    .phoneNumber("081222333444").roles(partnerRole).photoUrl(defaultPhotoUrl)
                    .createdAt(LocalDateTime.now()).isAccountNonExpired(true).isAccountNonLocked(true)
                    .isCredentialsNonExpired(true).isEnabled(true).isEmailVerified(true)
                    .build();
            Partner partner = Partner.builder()
                    .user(partnerUser).locationName("Baehaqi Motor")
                    .bankAccountName("Imam Baehaqi").bankAccountNumber("0987654321")
                    .bankName("Mandiri").isVerified(true).build();
            partnerUser.setPartnerDetail(partner);
            userRepository.save(partnerUser);
            System.out.println("[Rebike Initializer] Created PARTNER: mitra2@example.com | password: " + rawPassword);
        }

        if (!userRepository.existsByEmail("customer1@example.com")) {
            String rawPassword = "passcustomer1";
            Set<Role> customerRole = new HashSet<>();
            customerRole.add(roleService.getOrCreate(UserRole.CUSTOMER));

            User customerUser = User.builder()
                    .firstName("Budi").lastName("Santoso").username("budi")
                    .email("customer1@example.com").password(passwordEncoder.encode(rawPassword))
                    .phoneNumber("085611112222").roles(customerRole).photoUrl(defaultPhotoUrl)
                    .createdAt(LocalDateTime.now()).isAccountNonExpired(true).isAccountNonLocked(true)
                    .isCredentialsNonExpired(true).isEnabled(true).isEmailVerified(true)
                    .build();
            userRepository.save(customerUser);
            System.out.println("[Rebike Initializer] Created CUSTOMER: customer1@example.com | password: " + rawPassword);
        }

        if (!userRepository.existsByEmail("customer2@example.com")) {
            String rawPassword = "passcustomer2";
            Set<Role> customerRole = new HashSet<>();
            customerRole.add(roleService.getOrCreate(UserRole.CUSTOMER));

            User customerUser = User.builder()
                    .firstName("Citra").lastName("Lestari").username("citra")
                    .email("customer2@example.com").password(passwordEncoder.encode(rawPassword))
                    .phoneNumber("085733334444").roles(customerRole).photoUrl(defaultPhotoUrl)
                    .createdAt(LocalDateTime.now()).isAccountNonExpired(true).isAccountNonLocked(true)
                    .isCredentialsNonExpired(true).isEnabled(true).isEmailVerified(true)
                    .build();
            userRepository.save(customerUser);
            System.out.println("[Rebike Initializer] Created CUSTOMER: customer2@example.com | password: " + rawPassword);
        }

        if (!userRepository.existsByEmail("customer3@example.com")) {
            String rawPassword = "passcustomer3";
            Set<Role> customerRole = new HashSet<>();
            customerRole.add(roleService.getOrCreate(UserRole.CUSTOMER));

            User customerUser = User.builder()
                    .firstName("Dewi").lastName("Anggraini").username("dewi")
                    .email("customer3@example.com").password(passwordEncoder.encode(rawPassword))
                    .phoneNumber("081355556666").roles(customerRole).photoUrl(defaultPhotoUrl)
                    .createdAt(LocalDateTime.now()).isAccountNonExpired(true).isAccountNonLocked(true)
                    .isCredentialsNonExpired(true).isEnabled(true).isEmailVerified(true)
                    .build();
            userRepository.save(customerUser);
            System.out.println("[Rebike Initializer] Created CUSTOMER: customer3@example.com | password: " + rawPassword);
        }
    }

    private void createInitialBikes() {
        if (bikeRepository.count() > 0) {
            return;
        }

        Optional<User> mitra1Optional = userRepository.findByEmail("mitra1@example.com");
        Optional<User> mitra2Optional = userRepository.findByEmail("mitra2@example.com");

        if (mitra1Optional.isEmpty() || mitra2Optional.isEmpty()) {
            System.out.println("[Rebike Initializer] Skipping bike creation: Mitra not found.");
            return;
        }

        User mitra1 = mitra1Optional.get();
        User mitra2 = mitra2Optional.get();

        Set<UsagePolicy> allPolicies = new HashSet<>(usagePolicyRepository.findAll());
        List<Bike> bikesToCreate = new ArrayList<>();

        bikesToCreate.add(Bike.builder()
                .partner(mitra1)
                .name("Honda Vario 125 CBS")
                .brand("Honda")
                .plateNumber("N 1234 ABC")
                .year(2022)
                .machineCapacity("125cc")
                .transmissionType("AUTOMATIC")
                .weekdayPricePerDay(new BigDecimal("70000"))
                .weekendPricePerDay(new BigDecimal("85000"))
                .status(BikeStatus.AVAILABLE)
                .photoURL("https://i.ibb.co/6y4Yc6Z/honda-vario-125.png")
                .usagePolicies(allPolicies)
                .build());

        bikesToCreate.add(Bike.builder()
                .partner(mitra1)
                .name("Honda Scoopy Stylish")
                .brand("Honda")
                .plateNumber("N 5678 DEF")
                .year(2023)
                .machineCapacity("110cc")
                .transmissionType("AUTOMATIC")
                .weekdayPricePerDay(new BigDecimal("75000"))
                .weekendPricePerDay(new BigDecimal("90000"))
                .status(BikeStatus.AVAILABLE)
                .photoURL("https://i.ibb.co/3sY3jYx/honda-scoopy.png")
                .usagePolicies(allPolicies)
                .build());

        bikesToCreate.add(Bike.builder()
                .partner(mitra2)
                .name("Yamaha NMAX Connected")
                .brand("Yamaha")
                .plateNumber("N 9101 GHI")
                .year(2022)
                .machineCapacity("155cc")
                .transmissionType("AUTOMATIC")
                .weekdayPricePerDay(new BigDecimal("120000"))
                .weekendPricePerDay(new BigDecimal("150000"))
                .status(BikeStatus.AVAILABLE)
                .photoURL("https://i.ibb.co/WcWzWB9/yamaha-nmax.png")
                .usagePolicies(allPolicies)
                .build());

        bikesToCreate.add(Bike.builder()
                .partner(mitra2)
                .name("Honda PCX 160 ABS")
                .brand("Honda")
                .plateNumber("N 1121 JKL")
                .year(2023)
                .machineCapacity("160cc")
                .transmissionType("AUTOMATIC")
                .weekdayPricePerDay(new BigDecimal("130000"))
                .weekendPricePerDay(new BigDecimal("160000"))
                .status(BikeStatus.RENTED) // Contoh status berbeda
                .photoURL("https://i.ibb.co/QjgpT3M/honda-pcx-160.png")
                .usagePolicies(allPolicies)
                .build());

        bikeRepository.saveAll(bikesToCreate);
        System.out.println("[Rebike Initializer] Created " + bikesToCreate.size() + " initial bikes for development.");
    }

    private String generateRandomPassword() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}