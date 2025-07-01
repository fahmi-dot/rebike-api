package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.request.ChangePasswordRequest;
import com.doaibu.rebikeapi.dto.request.LoginRequest;
import com.doaibu.rebikeapi.dto.request.RegisterCustomerRequest;
import com.doaibu.rebikeapi.dto.request.RegisterPartnerRequest;
import com.doaibu.rebikeapi.dto.response.AdminPartnerResponse;
import com.doaibu.rebikeapi.dto.response.LoginResponse;
import com.doaibu.rebikeapi.dto.response.RegisterResponse;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.entity.Partner;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.PartnerRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.security.JwtUtil;
import com.doaibu.rebikeapi.service.EmailService;
import com.doaibu.rebikeapi.service.RoleService;
import com.doaibu.rebikeapi.service.UserService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final PartnerRepository partnerRepository;
    private final EmailService emailService;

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
    @Transactional
    public PagedResponse<AdminPartnerResponse> getAllPartners(int page, int limit) {
        Pageable pageable = PageRequest.of(page, limit);
        Role partnerRole = roleService.getOrCreate(UserRole.PARTNER);
        Set<Role> roles = new HashSet<>();
        roles.add(partnerRole);

        Page<User> userPage = userRepository.findByRolesIn(roles, pageable);

        List<AdminPartnerResponse> partnerResponses = userPage.getContent().stream()
                .map(this::mapToAdminPartnerResponse)
                .collect(Collectors.toList());

        return PagedResponse.<AdminPartnerResponse>builder()
                .data(partnerResponses)
                .page(userPage.getNumber())
                .limit(userPage.getSize())
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .build();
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

    @Override
    @Transactional
    public void processForgotPassword(String email, String feBaseUrl) {
        User user = userRepository.findByEmail(email);

        String token = UUID.randomUUID().toString();
        user.setResetPasswordToken(token);
        user.setResetPasswordTokenExpiry(LocalDateTime.now().plusHours(1));
        userRepository.save(user);

        String resetLink = feBaseUrl + "/reset-password/" + token;
        String emailText = "Anda menerima email ini karena Anda (atau orang lain) meminta untuk mereset password akun Rebike Anda.\n\n"
                + "Silakan klik link di bawah ini, atau salin dan tempel ke browser Anda untuk menyelesaikan proses:\n\n"
                + resetLink + "\n\n"
                + "Jika Anda tidak meminta ini, abaikan email ini dan password Anda akan tetap tidak berubah.";

        emailService.sendEmail(user.getEmail(), "Reset Password Akun Rebike", emailText);
    }

    @Override
    @Transactional
    public void resetPassword(String token, String newPassword) {
        User user = userRepository.findByResetPasswordToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token tidak valid atau telah digunakan."));

        if (user.getResetPasswordTokenExpiry().isBefore(LocalDateTime.now())) {
            user.setResetPasswordToken(null);
            user.setResetPasswordTokenExpiry(null);
            userRepository.save(user);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token telah kedaluwarsa.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetPasswordToken(null);
        user.setResetPasswordTokenExpiry(null);
        userRepository.save(user);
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