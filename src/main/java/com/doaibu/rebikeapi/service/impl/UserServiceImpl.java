package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.request.*;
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
import com.doaibu.rebikeapi.service.*;
import com.doaibu.rebikeapi.util.TokenHolder;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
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
    private final CloudinaryService cloudinaryService;
    private final EmailService emailService;
    private final JwtUtil jwtUtil;
    private final TokenHolder tokenHolder;
    private final NotificationService notificationService;
    private final Random random = new SecureRandom();
    private final long maxSize = 5 * 1024 * 1024; // 5MB

    @Override
    @Transactional
    public RegisterResponse registerCustomer(RegisterCustomerRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank() ||
                request.getPassword() == null || request.getPassword().isBlank()) {
            throw new CustomException.BadRequestException("Email and password are required.");
        }

        Optional<User> existingUserOptional = userRepository.findByEmail(request.getEmail());

        if (existingUserOptional.isPresent()) {
            User user = existingUserOptional.get();
            Set<UserRole> roleNames = user.getRoles().stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet());

            if (roleNames.contains(UserRole.CUSTOMER)) {
                throw new CustomException.ConflictException("Email already in use as customer.");
            }

            user.getRoles().add(roleService.getOrCreate(UserRole.CUSTOMER));
            userRepository.save(user);
            return mapToRegisterResponse(user);
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new CustomException.ConflictException("Username already in use.");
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
        if (request.getEmail() == null || request.getEmail().isBlank() ||
                request.getPassword() == null || request.getPassword().isBlank()) {
            throw new CustomException.BadRequestException("Email and password are required.");
        }

        User savedUser;
        Optional<User> existingUserOptional = userRepository.findByEmail(request.getEmail());

        if (existingUserOptional.isPresent()) {
            User user = existingUserOptional.get();
            Set<UserRole> roleNames = user.getRoles().stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet());

            if (roleNames.contains(UserRole.PARTNER)) {
                throw new CustomException.ConflictException("Email already in use as partner");
            }

            user.getRoles().add(roleService.getOrCreate(UserRole.PARTNER));

            Partner partner = Partner.builder()
                    .user(user)
                    .locationName(request.getLocationName())
                    .bankAccountName(request.getBankAccountName())
                    .bankAccountNumber(request.getBankAccountNumber())
                    .bankName(request.getBankName())
                    .isVerified(false)
                    .build();

            user.setPartnerDetail(partner);
            savedUser = userRepository.save(user);
        } else {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new CustomException.ConflictException("Username already in use.");
            }

            Set<Role> partnerRole = new HashSet<>();
            partnerRole.add(roleService.getOrCreate(UserRole.PARTNER));

            User user = buildUser(
                    request.getFirstName(),
                    request.getLastName(),
                    request.getUsername(),
                    request.getEmail(),
                    request.getPassword(),
                    request.getPhoneNumber(),
                    partnerRole
            );

            Partner partner = Partner.builder()
                    .user(user)
                    .isVerified(false)
                    .locationName(request.getLocationName())
                    .bankAccountName(request.getBankAccountName())
                    .bankAccountNumber(request.getBankAccountNumber())
                    .bankName(request.getBankName())
                    .build();

            user.setPartnerDetail(partner);
            savedUser = userRepository.save(user);
        }

        try {
            List<User> admins = userRepository.findAllByRoles_Name(UserRole.ADMIN);
            for (User admin : admins) {
                if (admin.getFcmToken() != null && !admin.getFcmToken().isEmpty()) {
                    String locationName = savedUser.getPartnerDetail() != null ? savedUser.getPartnerDetail().getLocationName() : "N/A";
                    notificationService.sendNotification(
                            admin.getFcmToken(),
                            "🆕 Pendaftaran Mitra Baru",
                            "Mitra '" + locationName + "' telah mendaftar dan menunggu verifikasi.",
                            Map.of("partnerId", savedUser.getId(), "screen", "PartnerVerification")
                    );
                }
            }
        } catch (Exception e) {
            System.err.println("Gagal mengirim notifikasi pendaftaran mitra ke admin: " + e.getMessage());
        }

        return mapToRegisterResponse(savedUser);
    }

    @Override
    @Transactional
    public void verifyEmailOtp(String email, String otp) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("User not found."));

        if (user.isEmailVerified()) {
            throw new CustomException.BadRequestException("Email has been verified.");
        }
        if (user.getOtpExpiryTime().isBefore(LocalDateTime.now())) {
            throw new CustomException.BadRequestException("OTP code has expired.");
        }
        if (!passwordEncoder.matches(otp, user.getVerificationOtp())) {
            throw new CustomException.BadRequestException("OTP code does not match.");
        }

        user.setEmailVerified(true);
        user.setEnabled(true);
        user.setVerificationOtp(null);
        user.setOtpExpiryTime(null);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void resendVerificationOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("User not found."));

        if (user.isEmailVerified()) {
            throw new CustomException.BadRequestException("Email has been verified.");
        }
        String newOtp = generateOtp();
        user.setVerificationOtp(passwordEncoder.encode(newOtp));
        user.setOtpExpiryTime(LocalDateTime.now().plusMinutes(10));
        userRepository.save(user);
        sendVerificationEmail(user, newOtp);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new CustomException.AuthenticationException("Email or password is incorrect."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new CustomException.AuthenticationException("Email or password is incorrect.");
        }
        if (!user.isEmailVerified()) {
            throw new CustomException.AuthorizationException("Email is not verified. Please try again.");
        }
        if (!user.isEnabled()) {
            throw new CustomException.AuthorizationException("Your account is disabled.");
        }

        String token = jwtUtil.generateToken(user);
        return LoginResponse.builder()
                .roles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))
                .token(token)
                .build();
    }

    @Override
    public PagedResponse<AdminPartnerResponse> getAllPartners(Pageable pageable) {
        Set<Role> roles = new HashSet<>();
        roles.add(roleService.getOrCreate(UserRole.PARTNER));

        Page<User> userPage = userRepository.findByRolesIn(roles, pageable);

        List<AdminPartnerResponse> partnerResponses = userPage.getContent().stream()
                .map(this::mapToAdminPartnerResponse)
                .collect(Collectors.toList());

        return PagedResponse.<AdminPartnerResponse>builder()
                .data(partnerResponses)
                .page(userPage.getNumber())
                .size(userPage.getSize())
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
    public void updateProfile(UpdateUserProfileRequest request, MultipartFile file) {
        String username = tokenHolder.getUsername();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));

        if (file != null && !file.isEmpty()) {
            if (file.getSize() > maxSize) {
                throw new CustomException.BadRequestException("File size exceeds 5MB limit.");
            }

            String fileName = file.getOriginalFilename();
            if (fileName != null && !fileName.endsWith(".jpg") && !fileName.endsWith(".jpeg") && !fileName.endsWith(".png")) {
                throw new CustomException.BadRequestException("Only JPG/PNG files are allowed.");
            }

            String url = cloudinaryService.uploadFile(file, "profile_pictures");
            user.setPhotoUrl(url);
        }

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setUsername(request.getUsername());
        user.setPhoneNumber(request.getPhoneNumber());
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void verifyPartner(String partnerId) {
        Partner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));

        partner.setVerified(!partner.isVerified());
        partnerRepository.save(partner);
    }

    @Override
    @Transactional
    public void processForgotPassword(String email, String feBaseUrl) {
        userRepository.findByEmail(email).ifPresent(user -> {
            String otp = generateOtp();
            user.setResetPasswordToken(passwordEncoder.encode(otp));
            user.setResetPasswordTokenExpiry(LocalDateTime.now().plusMinutes(10));
            userRepository.save(user);

            String emailText = "Anda menerima email ini karena ada permintaan untuk mereset password akun Rebike Anda.\n\n"
                    + "Gunakan kode OTP ini untuk melanjutkan: \n\n"
                    + "Kode OTP: " + otp + "\n\n"
                    + "PENTING: Kode ini hanya berlaku selama 10 menit. Jika Anda tidak meminta ini, abaikan email ini.";

            emailService.sendEmail(user.getEmail(), "Reset Password Rebike (Berlaku 10 Menit)", emailText);
        });
    }

    @Override
    @Transactional
    public void resetPasswordWithOtp(ResetPasswordWithOtpRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("User not found."));

        if (user.getResetPasswordToken() == null || user.getResetPasswordTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new CustomException.BadRequestException("OTP code has expired.");
        }
        if (!passwordEncoder.matches(request.getOtp(), user.getResetPasswordToken())) {
            throw new CustomException.BadRequestException("OTP code does not match.");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetPasswordToken(null);
        user.setResetPasswordTokenExpiry(null);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        String username = tokenHolder.getUsername();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Old password is incorrect.");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Confirm password does not match.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public User processOAuthPostLogin(String email, String name) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            Set<Role> customerRole = new HashSet<>();
            customerRole.add(roleService.getOrCreate(UserRole.CUSTOMER));

            User newUser = User.builder()
                    .email(email).username(email).firstName(name)
                    .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .roles(customerRole).createdAt(LocalDateTime.now())
                    .isAccountNonExpired(true).isAccountNonLocked(true).isCredentialsNonExpired(true)
                    .isEnabled(true).isEmailVerified(true)
                    .build();

            return userRepository.save(newUser);
        });
    }

    @Override
    @Transactional
    public void updateFcmToken(UpdateFcmTokenRequest request) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email;

        if (principal instanceof UserDetails) {
            email = ((UserDetails) principal).getUsername();
        } else {
            email = principal.toString();
        }

        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("User with email '" + email + "' not found"));

        currentUser.setFcmToken(request.getFcmToken());
        userRepository.save(currentUser);
    }

    private String generateOtp() {
        return String.format("%06d", random.nextInt(999999));
    }

    private void sendVerificationEmail(User user, String otp) {
        String emailText = "Gunakan kode OTP ini untuk verifikasi email Rebike Anda.\n\n"
                + "Kode OTP: " + otp + "\n\n"
                + "PENTING: Kode ini hanya berlaku selama 10 menit. Jangan berikan kode ini kepada siapapun.";

        emailService.sendEmail(user.getEmail(), "Verifikasi Email Rebike (Berlaku 10 Menit)", emailText);
    }

    private User buildUser(String firstName, String lastName, String username, String email, String password, String phoneNumber, Set<Role> roles) {
        String otp = generateOtp();
        String defaultPhotoUrl = "https://res.cloudinary.com/dpqk0grzl/image/upload/default-photo-profile_pqodkq.png";

        User user = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(password))
                .phoneNumber(phoneNumber)
                .photoUrl(defaultPhotoUrl)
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