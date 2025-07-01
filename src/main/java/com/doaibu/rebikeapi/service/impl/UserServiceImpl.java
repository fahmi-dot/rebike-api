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

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;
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
    private final Random random = new SecureRandom();

    private String generateOtp() {
        return String.format("%06d", random.nextInt(999999));
    }

    private void sendVerificationEmail(User user, String otp) {
        String emailText = "Terima kasih telah mendaftar di Rebike. Gunakan kode OTP ini untuk verifikasi email Anda: \n\n"
                + otp + "\n\n"
                + "Kode ini akan kedaluwarsa dalam 10 menit.";
        emailService.sendEmail(user.getEmail(), "Verifikasi Email Rebike", emailText);
    }

    private User buildUser(String firstName, String lastName, String username, String email, String password, String phoneNumber, Set<Role> roles) {
        String otp = generateOtp();

        User user = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(password))
                .phoneNumber(phoneNumber)
                .roles(roles)
                .createdAt(LocalDateTime.now())
                .isAccountNonExpired(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .isEnabled(false)
                .isEmailVerified(false)
                .verificationOtp(passwordEncoder.encode(otp))
                .otpExpiryTime(LocalDateTime.now().plusMinutes(10))
                .build();

        sendVerificationEmail(user, otp);
        return user;
    }

    @Override
    @Transactional
    public RegisterResponse registerCustomer(RegisterCustomerRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new CustomException.ConflictException("Email sudah terdaftar.");
        }
        Set<Role> customerRole = new HashSet<>();
        customerRole.add(roleService.getOrCreate(UserRole.CUSTOMER));

        User user = buildUser(request.getFirstName(), request.getLastName(), request.getUsername(), request.getEmail(), request.getPassword(), request.getPhoneNumber(), customerRole);
        userRepository.save(user);
        return mapToRegisterResponse(user);
    }

    @Override
    @Transactional
    public RegisterResponse registerPartner(RegisterPartnerRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new CustomException.ConflictException("Email sudah terdaftar.");
        }
        Set<Role> partnerRole = new HashSet<>();
        partnerRole.add(roleService.getOrCreate(UserRole.PARTNER));

        User user = buildUser(request.getFirstName(), request.getLastName(), request.getUsername(), request.getEmail(), request.getPassword(), request.getPhoneNumber(), partnerRole);

        Partner partner = Partner.builder()
                .user(user)
                .locationName(request.getLocationName())
                .bankAccountName(request.getBankAccountName())
                .bankAccountNumber(request.getBankAccountNumber())
                .bankName(request.getBankName())
                .isVerified(false)
                .build();
        user.setPartnerDetail(partner);

        userRepository.save(user);
        return mapToRegisterResponse(user);
    }

    @Override
    @Transactional
    public void verifyEmailOtp(String email, String otp) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new CustomException.ResourceNotFoundException("Pengguna tidak ditemukan.");
        }
        if (user.isEmailVerified()) {
            throw new CustomException.BadRequestException("Email sudah diverifikasi.");
        }
        if (user.getOtpExpiryTime().isBefore(LocalDateTime.now())) {
            throw new CustomException.BadRequestException("Kode OTP telah kedaluwarsa.");
        }
        if (!passwordEncoder.matches(otp, user.getVerificationOtp())) {
            throw new CustomException.BadRequestException("Kode OTP tidak valid.");
        }
        user.setEmailVerified(true);
        user.setEnabled(true);
        user.setVerificationOtp(null);
        user.setOtpExpiryTime(null);
        userRepository.save(user);
    }

    @Override
    public void resendVerificationOtp(String email) {
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new CustomException.AuthenticationException("Email atau password salah.");
        }
        if (!user.isEmailVerified()) {
            throw new CustomException.AuthorizationException("Email belum diverifikasi. Silakan cek email Anda untuk OTP.");
        }
        if (!user.isEnabled()) {
            throw new CustomException.AuthorizationException("Akun Anda dinonaktifkan.");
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
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));

        partner.setVerified(isVerified);
        partnerRepository.save(partner);
    }

    @Override
    @Transactional
    public PagedResponse<AdminPartnerResponse> getAllPartners(int page, int limit) {
        Pageable pageable = PageRequest.of(page, limit);

        Set<Role> roles = new HashSet<>();
        roles.add(roleService.getOrCreate(UserRole.PARTNER));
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
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));

        if (user.getRoles().stream().noneMatch(role -> role.getName().equals(UserRole.PARTNER))) {
            throw new CustomException.BadRequestException("User is not a partner.");
        }

        return mapToAdminPartnerResponse(user);
    }

    @Override
    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password lama tidak sesuai.");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Password baru dan konfirmasi password tidak cocok.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void processForgotPassword(String email, String feBaseUrl) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new CustomException.ResourceNotFoundException("Email tidak terdaftar.");
        }
        String otp = generateOtp();
        user.setResetPasswordToken(passwordEncoder.encode(otp));
        user.setResetPasswordTokenExpiry(LocalDateTime.now().plusMinutes(10));
        userRepository.save(user);

        String emailText = "Anda menerima email ini karena ada permintaan untuk mereset password akun Rebike Anda.\n\n"
                + "Gunakan kode OTP ini untuk melanjutkan proses: \n\n"
                + otp + "\n\n"
                + "Jika Anda tidak meminta ini, abaikan email ini.";

        emailService.sendEmail(user.getEmail(), "Reset Password Akun Rebike", emailText);
    }

    @Override
    @Transactional
    public void resetPassword(String token, String newPassword) {
        String email = token;
        String[] parts = newPassword.split(":", 2);
        String otp = parts[0];
        String actualNewPassword = parts[1];

        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new CustomException.ResourceNotFoundException("Pengguna tidak ditemukan.");
        }

        if (user.getResetPasswordToken() == null || user.getResetPasswordTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new CustomException.BadRequestException("Kode OTP tidak valid atau telah kedaluwarsa.");
        }

        if (!passwordEncoder.matches(otp, user.getResetPasswordToken())) {
            throw new CustomException.BadRequestException("Kode OTP salah.");
        }

        user.setPassword(passwordEncoder.encode(actualNewPassword));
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