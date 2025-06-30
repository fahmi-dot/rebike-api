package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.request.ChangePasswordRequest;
import com.doaibu.rebikeapi.dto.request.LoginRequest;
import com.doaibu.rebikeapi.dto.request.RegisterCustomerRequest;
import com.doaibu.rebikeapi.dto.request.RegisterPartnerRequest;
import com.doaibu.rebikeapi.dto.response.AdminPartnerResponse;
import com.doaibu.rebikeapi.dto.response.LoginResponse;
import com.doaibu.rebikeapi.entity.Partner;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.repository.PartnerRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.security.JwtUtil;
import com.doaibu.rebikeapi.service.RoleService;
import com.doaibu.rebikeapi.service.UserService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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
    public String registerCustomer(RegisterCustomerRequest registerCustomerRequest) {
        String result = existChecker(registerCustomerRequest.getEmail());
        if (result.equals("Pass")) {
            Set<Role> roles = new HashSet<>();
            roles.add(roleService.getOrCreate(UserRole.CUSTOMER));
            User user = mapToCustomer(registerCustomerRequest, roles);
            userRepository.save(user);

            return "Success";
        }
        return result;
    }

    @Override
    @Transactional
    public String registerPartner(RegisterPartnerRequest registerPartnerRequest) {
        String result = existChecker(registerPartnerRequest.getEmail());
        if (result.equals("Pass")) {
            Set<Role> roles = new HashSet<>();
            roles.add(roleService.getOrCreate(UserRole.PARTNER));
            User user = mapToPartner(registerPartnerRequest, roles);
            userRepository.save(user);

            return "Success";
        }
        return result;
    }

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("Username or password is incorrect"));
        if (passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            String token = jwtUtil.generateToken(user.getUsername(), user.getAuthorities());
            return LoginResponse.builder().token(token).build();
        }
        return null;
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
    @Transactional
    public List<AdminPartnerResponse> getAllPartners() {
        return userRepository.findAll().stream()
                .filter(user -> user.getRoles().stream().anyMatch(role -> role.getName().equals(UserRole.PARTNER)))
                .map(this::mapToAdminPartnerResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AdminPartnerResponse getPartnerById(String partnerId) {
        User user = userRepository.findById(partnerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Partner not found"));

        if (user.getRoles().stream().noneMatch(role -> role.getName().equals(UserRole.PARTNER))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not a partner");
        }
        return mapToAdminPartnerResponse(user);
    }

    @Override
    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password lama tidak sesuai.");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password baru dan konfirmasi password tidak cocok.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private User mapToCustomer(RegisterCustomerRequest registerCustomerRequest, Set<Role> roles) {
        return User.builder()
                .firstName(registerCustomerRequest.getFirstName())
                .lastName(registerCustomerRequest.getLastName())
                .username(registerCustomerRequest.getEmail().split("@")[0])
                .email(registerCustomerRequest.getEmail())
                .password(passwordEncoder.encode(registerCustomerRequest.getPassword()))
                .phoneNumber(registerCustomerRequest.getPhoneNumber())
                .roles(roles)
                .createdAt(LocalDateTime.now())
                .isAccountNonExpired(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .isEnabled(true)
                .build();
    }

    private User mapToPartner(RegisterPartnerRequest registerPartnerRequest, Set<Role> roles) {
        User user = User.builder()
                .firstName(registerPartnerRequest.getFirstName())
                .lastName(registerPartnerRequest.getLastName())
                .username(registerPartnerRequest.getEmail().split("@")[0])
                .email(registerPartnerRequest.getEmail())
                .password(passwordEncoder.encode(registerPartnerRequest.getPassword()))
                .phoneNumber(registerPartnerRequest.getPhoneNumber())
                .roles(roles)
                .createdAt(LocalDateTime.now())
                .isAccountNonExpired(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .isEnabled(true)
                .build();
        Partner partner = Partner.builder()
                .user(user)
                .locationName(registerPartnerRequest.getLocationName())
                .bankAccountName(registerPartnerRequest.getBankAccountName())
                .bankAccountNumber(registerPartnerRequest.getBankAccountNumber())
                .bankName(registerPartnerRequest.getBankName())
                .build();
        user.setPartnerDetail(partner);

        return user;
    }

    private String existChecker(String email) {
        if (userRepository.existsByEmail(email)) {
            return "Email already exists";
        }
        return "Pass";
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