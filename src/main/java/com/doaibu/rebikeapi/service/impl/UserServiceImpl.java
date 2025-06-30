package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.request.LoginRequest;
import com.doaibu.rebikeapi.dto.request.RegisterCustomerRequest;
import com.doaibu.rebikeapi.dto.request.RegisterPartnerRequest;
import com.doaibu.rebikeapi.dto.response.AdminPartnerResponse;
import com.doaibu.rebikeapi.dto.response.LoginResponse;
import com.doaibu.rebikeapi.dto.response.RegisterResponse;
import com.doaibu.rebikeapi.entity.Partner;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.PartnerRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.security.JwtUtil;
import com.doaibu.rebikeapi.service.RoleService;
import com.doaibu.rebikeapi.service.UserService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final PartnerRepository partnerRepository;

    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public RegisterResponse registerCustomer(RegisterCustomerRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank() ||
                request.getPassword() == null || request.getPassword().isBlank()) {
            throw new CustomException.BadRequestException("Email and password are required");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            User user = userRepository.findByEmail(request.getEmail());
            Set<Role> roles = user.getRoles();
            Set<UserRole> roleNames = roles.stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet());

            if (roleNames.contains(UserRole.CUSTOMER)) {
                throw new CustomException.ConflictException("Email already in use as customer");
            }

            roles.add(roleService.getOrCreate(UserRole.CUSTOMER));
            user.setRoles(roles);
            userRepository.save(user);

            return mapToRegisterResponse(user);
        }

        Set<Role> customerRole = new HashSet<>();
        customerRole.add(roleService.getOrCreate(UserRole.CUSTOMER));

        User user = mapToCustomer(request, customerRole);
        userRepository.save(user);

        return mapToRegisterResponse(user);
    }

    @Override
    @Transactional
    public RegisterResponse registerPartner(RegisterPartnerRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank() ||
                request.getPassword() == null || request.getPassword().isBlank()) {
            throw new CustomException.BadRequestException("Email and password are required");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            User user = userRepository.findByEmail(request.getEmail());
            Set<Role> roles = user.getRoles();
            Set<UserRole> roleNames = roles.stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet());

            System.out.println(roleNames);

            if (roleNames.contains(UserRole.PARTNER)) {
                throw new CustomException.ConflictException("Email already in use as partner");
            }

            roles.add(roleService.getOrCreate(UserRole.PARTNER));
            user.setRoles(roles);

            Partner partner = Partner.builder()
                    .user(user)
                    .locationName(request.getLocationName())
                    .bankAccountName(request.getBankAccountName())
                    .bankAccountNumber(request.getBankAccountNumber())
                    .bankName(request.getBankName())
                    .build();

            user.setPartnerDetail(partner);
            userRepository.save(user);

            return mapToRegisterResponse(user);
        }

        Set<Role> partnerRole = new HashSet<>();
        partnerRole.add(roleService.getOrCreate(UserRole.PARTNER));

        User user = mapToPartner(request, partnerRole);
        userRepository.save(user);

        return mapToRegisterResponse(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank() ||
                request.getPassword() == null || request.getPassword().isBlank()) {
            throw new CustomException.BadRequestException("Email and password are required");
        }

        User user = userRepository.findByEmail(request.getEmail());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new CustomException.AuthenticationException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getAuthorities());

        return LoginResponse.builder()
                .roles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))
                .token(token)
                .build();
    }

    @Override
    @Transactional
    public void verifyPartner(String partnerId, boolean isVerified) {
        Partner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new RuntimeException("Partner not found"));

        partner.setVerified(isVerified);
        partnerRepository.save(partner);
    }

    @Override
    public List<AdminPartnerResponse> getAllPartners() {
        return userRepository.findAll().stream()
                .filter(user -> user.getRoles().stream()
                        .anyMatch(role -> role.getName().equals(UserRole.PARTNER)))
                .map(this::mapToAdminPartnerResponse)
                .collect(Collectors.toList());

    }

    private User mapToCustomer(RegisterCustomerRequest request, Set<Role> roles) {
        return User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .roles(roles)
                .createdAt(LocalDateTime.now())
                .isAccountNonExpired(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .isEnabled(true)
                .build();
    }

    private User mapToPartner(RegisterPartnerRequest request, Set<Role> roles) {
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .roles(roles)
                .createdAt(LocalDateTime.now())
                .isAccountNonExpired(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .isEnabled(true)
                .build();

        Partner partner = Partner.builder()
                .user(user)
                .locationName(request.getLocationName())
                .bankAccountName(request.getBankAccountName())
                .bankAccountNumber(request.getBankAccountNumber())
                .bankName(request.getBankName())
                .build();

        user.setPartnerDetail(partner);
        return user;
    }

    private RegisterResponse mapToRegisterResponse(User user) {
        return RegisterResponse.builder()
                .userID(user.getId())
                .email(user.getEmail())
                .build();
    }

    private AdminPartnerResponse mapToAdminPartnerResponse(User user) {
        Partner partnerDetails = user.getPartnerDetail();

        return AdminPartnerResponse.builder()
                .id(user.getId())
                .name(user.getFirstName() + " " + user.getLastName())
                .email(user.getEmail())
                .locationName(partnerDetails != null ? partnerDetails.getLocationName() : "N/A")
                .totalBikes(user.getOwnedBikes() != null ? user.getOwnedBikes().size() : 0)
                .isVerified(partnerDetails != null && partnerDetails.isVerified())
                .build();
    }
}