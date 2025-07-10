package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.request.*;
import com.doaibu.rebikeapi.dto.response.LoginResponse;
import com.doaibu.rebikeapi.dto.response.RegisterResponse;
import com.doaibu.rebikeapi.entity.Partner;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.security.JwtUtil;
import com.doaibu.rebikeapi.service.*;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.commons.text.similarity.FuzzyScore;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);
    private static final int OTP_EXPIRY_MINUTES = 10;
    private static final int MINIMUM_NAME_MATCH_SCORE = 15;

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final JwtUtil jwtUtil;
    private final NotificationService notificationService;
    private final UserService userService;
    private final Random random = new SecureRandom();

    @Value("${app.user.default-photo-url}")
    private String defaultPhotoUrl;


    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String googleClientId;

    private Point createPoint(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            return null;
        }
        GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
        return geometryFactory.createPoint(new Coordinate(longitude, latitude));
    }
    @Override
    @Transactional
    public RegisterResponse registerCustomer(RegisterCustomerRequest request) {
        try {
            if (request.getEmail() == null || request.getEmail().isBlank() ||
                    request.getPassword() == null || request.getPassword().isBlank()) {
                throw new CustomException.BadRequestException("Email and password are required.");
            }

            Optional<User> existingUserOptional = userRepository.findByEmail(request.getEmail());

            if (existingUserOptional.isPresent()) {
                User existingUser = existingUserOptional.get();
                if (existingUser.isEmailVerified()) {
                    throw new CustomException.ConflictException("Email already in use and verified. Please login or use 'Forgot Password'.");
                } else {
                    String newOtp = generateOtp();
                    existingUser.setVerificationOtp(passwordEncoder.encode(newOtp));
                    existingUser.setOtpExpiryTime(LocalDateTime.now().plusMinutes(10));
                    userRepository.save(existingUser);
                    sendVerificationEmail(existingUser, newOtp);

                    return RegisterResponse.builder()
                            .userID(existingUser.getId())
                            .email(existingUser.getEmail())
                            .build();
                }
            }

            if (userRepository.existsByUsername(request.getUsername())) {
                throw new CustomException.ConflictException("Username already in use.");
            }

            Set<Role> customerRole = new HashSet<>();
            customerRole.add(roleService.getOrCreate(UserRole.CUSTOMER));
            User user = buildUser(request.getFirstName(), request.getLastName(), request.getUsername(), request.getEmail(), request.getPassword(), request.getPhoneNumber(), customerRole);
            User savedUser = userRepository.save(user);
            return mapToRegisterResponse(savedUser);
        } catch (CustomException.BadRequestException e) {
            logger.error("Failed to send verification email for {}. Rolling back transaction.", request.getEmail());
            throw e;
        }
    }

    @Override
    @Transactional
    public RegisterResponse registerPartner(RegisterPartnerRequest request) {
        User savedUser;
        try {
            if (request.getEmail() == null || request.getEmail().isBlank() ||
                    request.getPassword() == null || request.getPassword().isBlank()) {
                throw new CustomException.BadRequestException("Email and password are required.");
            }

            Optional<User> existingUserOptional = userRepository.findByEmail(request.getEmail());

            if (existingUserOptional.isPresent()) {
                User existingUser = existingUserOptional.get();
                if (existingUser.isEmailVerified()) {
                    throw new CustomException.ConflictException("Email already in use and verified. Please login or use 'Forgot Password'.");
                } else {
                    String newOtp = generateOtp();
                    existingUser.setVerificationOtp(passwordEncoder.encode(newOtp));
                    existingUser.setOtpExpiryTime(LocalDateTime.now().plusMinutes(10));
                    userRepository.save(existingUser);
                    sendVerificationEmail(existingUser, newOtp);

                    return RegisterResponse.builder()
                            .userID(existingUser.getId())
                            .email(existingUser.getEmail())
                            .build();
                }
            }

            if (userRepository.existsByUsername(request.getUsername())) {
                throw new CustomException.ConflictException("Username already in use.");
            }

            Set<Role> partnerRole = new HashSet<>();
            partnerRole.add(roleService.getOrCreate(UserRole.PARTNER));
            User user = buildUser(
                    request.getFirstName(), request.getLastName(), request.getUsername(),
                    request.getEmail(), request.getPassword(), request.getPhoneNumber(),
                    partnerRole
            );
            Partner partner = Partner.builder()
                    .user(user)
                    .isVerified(false)
                    .locationName(request.getLocationName())
                    .bankAccountName(request.getBankAccountName())
                    .bankAccountNumber(request.getBankAccountNumber())
                    .bankName(request.getBankName())
                    .location(createPoint(request.getLatitude(), request.getLongitude()))
                    .build();

            user.setPartnerDetail(partner);
            savedUser = userRepository.save(user);

            Partner partnerDetail = savedUser.getPartnerDetail();
            if (isPartnerDataTrustworthy(savedUser, partnerDetail)) {
                userService.verifyPartner(savedUser.getId(), true);
                logger.info("[AI Assistant] Auto-verified partner: {}", savedUser.getEmail());
            }

        } catch (CustomException.BadRequestException e) {
            logger.error("Failed to send verification email for partner {}. Rolling back transaction.", request.getEmail());
            throw e;
        }

        try {
            List<User> admins = userRepository.findAllByRoles_Name(UserRole.ADMIN);
            for (User admin : admins) {
                if (admin.getFcmToken() != null && !admin.getFcmToken().isEmpty()) {
                    String locationName = savedUser.getPartnerDetail() != null ?
                            savedUser.getPartnerDetail().getLocationName() : "N/A";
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

    private boolean isPartnerDataTrustworthy(User user, Partner partner) {
        if (user == null || partner == null) {
            return false;
        }

        if (partner.getBankName() == null || partner.getBankAccountNumber() == null || partner.getBankAccountName() == null) {
            return false;
        }

        FuzzyScore fuzzyScore = new FuzzyScore(Locale.ENGLISH);
        String fullName = (user.getFirstName() + " " + user.getLastName()).toLowerCase();
        String bankAccountName = partner.getBankAccountName().toLowerCase();

        Integer score = fuzzyScore.fuzzyScore(fullName, bankAccountName);

        if (score < MINIMUM_NAME_MATCH_SCORE) {
            logger.warn("[AI Assistant] Partner verification check failed for {}. Reason: Name mismatch (Score: {})", user.getEmail(), score);
            return false;
        }

        logger.info("[AI Assistant] Partner verification check passed for {}. Name match score: {}", user.getEmail(), score);
        return true;
    }

    @Override
    @Transactional
    public RegisterResponse registerAdmin(RegisterCustomerRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new CustomException.ConflictException("Email already in use.");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new CustomException.ConflictException("Username already in use.");
        }

        Set<Role> adminRole = new HashSet<>();
        adminRole.add(roleService.getOrCreate(UserRole.ADMIN));

        User user = buildUser(request.getFirstName(), request.getLastName(), request.getUsername(), request.getEmail(), request.getPassword(), request.getPhoneNumber(), adminRole);

        User savedUser = userRepository.save(user);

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
        user.setOtpExpiryTime(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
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
    @Transactional
    public void processForgotPassword(String email, String feBaseUrl) {
        userRepository.findByEmail(email).ifPresent(user -> {
            String otp = generateOtp();
            user.setResetPasswordToken(passwordEncoder.encode(otp));
            user.setResetPasswordTokenExpiry(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
            userRepository.save(user);

            String emailText = "Anda menerima email ini karena ada permintaan untuk mereset password akun Rebike Anda.\n\n"
                    + "Gunakan kode OTP ini untuk melanjutkan: \n\n"
                    + "Kode OTP: " + otp + "\n\n"
                    + "PENTING: Kode ini hanya berlaku selama " + OTP_EXPIRY_MINUTES + " menit. Jika Anda tidak meminta ini, abaikan email ini.";

            emailService.sendEmail(user.getEmail(), "Reset Password Rebike (Berlaku " + OTP_EXPIRY_MINUTES + " Menit)", emailText);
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
    public LoginResponse loginWithGoogle(GoogleLoginRequest request) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            GoogleIdToken idToken = verifier.verify(request.getToken());
            if (idToken == null) {
                throw new CustomException.AuthenticationException("Invalid Google ID Token.");
            }

            GoogleIdToken.Payload payload = idToken.getPayload();
            String email = payload.getEmail();
            String name = (String) payload.get("name");

            User user = processOAuthPostLogin(email, name);

            String appToken = jwtUtil.generateToken(user);
            return LoginResponse.builder()
                    .roles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))
                    .token(appToken)
                    .build();

        } catch (GeneralSecurityException | IOException e) {
            logger.error("Error verifying Google token", e);
            throw new CustomException.AuthenticationException("Failed to verify Google token.");
        }
    }


    private String generateOtp() {
        return String.format("%06d", random.nextInt(999999));
    }

    private void sendVerificationEmail(User user, String otp) {
        String emailText = "Gunakan kode OTP ini untuk verifikasi email Rebike Anda.\n\n"
                + "Kode OTP: " + otp + "\n\n"
                + "PENTING: Kode ini hanya berlaku selama " + OTP_EXPIRY_MINUTES + " menit. Jangan berikan kode ini kepada siapapun.";
        emailService.sendEmail(user.getEmail(), "Verifikasi Email Rebike (Berlaku " + OTP_EXPIRY_MINUTES + " Menit)", emailText);
    }

    private User buildUser(String firstName, String lastName, String username, String email, String password, String phoneNumber, Set<Role> roles) {
        String otp = generateOtp();
        User user = User.builder()
                .firstName(firstName).lastName(lastName)
                .username(username).email(email)
                .password(passwordEncoder.encode(password))
                .phoneNumber(phoneNumber)
                .photoUrl(defaultPhotoUrl)
                .roles(roles).createdAt(LocalDateTime.now())
                .isAccountNonExpired(true).isAccountNonLocked(true).isCredentialsNonExpired(true)
                .isEnabled(false).isEmailVerified(false)
                .verificationOtp(passwordEncoder.encode(otp))
                .otpExpiryTime(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES))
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
}