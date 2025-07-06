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
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.commons.text.similarity.FuzzyScore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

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

    @Override //
    @Transactional //
    public RegisterResponse registerCustomer(RegisterCustomerRequest request) {
        try {
            if (request.getEmail() == null || request.getEmail().isBlank() ||
                    request.getPassword() == null || request.getPassword().isBlank()) {
                throw new CustomException.BadRequestException("Email and password are required."); // [cite: 892, 893]
            }

            // --- PERUBAHAN DIMULAI DI SINI ---
            Optional<User> existingUserOptional = userRepository.findByEmail(request.getEmail()); // [cite: 788]

            if (existingUserOptional.isPresent()) {
                User existingUser = existingUserOptional.get();
                if (existingUser.isEmailVerified()) { // [cite: 737]
                    // Jika email sudah terverifikasi, berarti akun sudah sepenuhnya terdaftar.
                    throw new CustomException.ConflictException("Email already in use and verified. Please login or use 'Forgot Password'."); // [cite: 893]
                } else {
                    // Jika email sudah ada tapi belum terverifikasi, kita bisa asumsikan pengguna ingin melanjutkan verifikasi.
                    // Kirim ulang OTP dan berikan respons yang sesuai.
                    // Penting: Di sini Anda mungkin ingin memperbarui OTP dan waktu kedaluwarsanya di user yang sudah ada.
                    String newOtp = generateOtp(); //
                    existingUser.setVerificationOtp(passwordEncoder.encode(newOtp)); // [cite: 737]
                    existingUser.setOtpExpiryTime(LocalDateTime.now().plusMinutes(10)); // [cite: 738]
                    userRepository.save(existingUser); //
                    sendVerificationEmail(existingUser, newOtp); //

                    return RegisterResponse.builder()
                            .userID(existingUser.getId()) //
                            .email(existingUser.getEmail()) //
                            .build(); //
                }
            }
            // --- PERUBAHAN BERAKHIR DI SINI ---


            if (userRepository.existsByUsername(request.getUsername())) { // [cite: 894]
                throw new CustomException.ConflictException("Username already in use."); // [cite: 895]
            }

            Set<Role> customerRole = new HashSet<>(); //
            customerRole.add(roleService.getOrCreate(UserRole.CUSTOMER)); // [cite: 895]
            User user = buildUser(request.getFirstName(), request.getLastName(), request.getUsername(), request.getEmail(), request.getPassword(), request.getPhoneNumber(), customerRole); // [cite: 896]
            User savedUser = userRepository.save(user); //
            return mapToRegisterResponse(savedUser); // [cite: 897]
        } catch (CustomException.BadRequestException e) {
            logger.error("Failed to send verification email for {}. Rolling back transaction.", request.getEmail()); // [cite: 897]
            throw e; // [cite: 898]
        }
    }

    @Override //
    @Transactional //
    public RegisterResponse registerPartner(RegisterPartnerRequest request) {
        User savedUser; // [cite: 898]
        try {
            if (request.getEmail() == null || request.getEmail().isBlank() ||
                    request.getPassword() == null || request.getPassword().isBlank()) {
                throw new CustomException.BadRequestException("Email and password are required."); // [cite: 899, 900]
            }

            // --- PERUBAHAN DIMULAI DI SINI (MIRIP DENGAN REGISTER CUSTOMER) ---
            Optional<User> existingUserOptional = userRepository.findByEmail(request.getEmail()); // [cite: 788]

            if (existingUserOptional.isPresent()) {
                User existingUser = existingUserOptional.get();
                if (existingUser.isEmailVerified()) { // [cite: 737]
                    // Jika email sudah terverifikasi, berarti akun sudah sepenuhnya terdaftar.
                    throw new CustomException.ConflictException("Email already in use and verified. Please login or use 'Forgot Password'."); // [cite: 900]
                } else {
                    // Jika email sudah ada tapi belum terverifikasi, Anda bisa memilih untuk:
                    // 1. Mengirim ulang OTP dan mengembalikan respons yang sesuai.
                    // 2. Jika Anda tidak ingin partner auto-resend OTP saat register ulang,
                    //    Anda bisa lempar exception dengan pesan yang mengarahkan mereka ke resend OTP.
                    //    Untuk tujuan ini, saya akan asumsikan kita kirim ulang OTP juga.

                    String newOtp = generateOtp(); //
                    existingUser.setVerificationOtp(passwordEncoder.encode(newOtp)); // [cite: 737]
                    existingUser.setOtpExpiryTime(LocalDateTime.now().plusMinutes(10)); // [cite: 738]
                    userRepository.save(existingUser); //
                    sendVerificationEmail(existingUser, newOtp); //

                    return RegisterResponse.builder()
                            .userID(existingUser.getId()) //
                            .email(existingUser.getEmail()) //
                            .build(); //
                }
            }
            // --- PERUBAHAN BERAKHIR DI SINI ---

            if (userRepository.existsByUsername(request.getUsername())) { // [cite: 901]
                throw new CustomException.ConflictException("Username already in use."); // [cite: 902]
            }

            Set<Role> partnerRole = new HashSet<>(); //
            partnerRole.add(roleService.getOrCreate(UserRole.PARTNER)); // [cite: 902]
            User user = buildUser(
                    request.getFirstName(), request.getLastName(), request.getUsername(),
                    request.getEmail(), request.getPassword(), request.getPhoneNumber(),
                    partnerRole //
            ); // [cite: 903]
            Partner partner = Partner.builder()
                    .user(user) //
                    .isVerified(false) //
                    .locationName(request.getLocationName()) //
                    .bankAccountName(request.getBankAccountName()) //
                    .bankAccountNumber(request.getBankAccountNumber()) // [cite: 905]
                    .bankName(request.getBankName()) //
                    .build(); // [cite: 905]
            user.setPartnerDetail(partner); // [cite: 906]
            savedUser = userRepository.save(user); //

            Partner partnerDetail = savedUser.getPartnerDetail(); //
            if (isPartnerDataTrustworthy(savedUser, partnerDetail)) { //
                userService.verifyPartner(savedUser.getId(), true); //
                logger.info("[AI Assistant] Auto-verified partner: {}", savedUser.getEmail()); // [cite: 907]
            }

        } catch (CustomException.BadRequestException e) {
            logger.error("Failed to send verification email for partner {}. Rolling back transaction.", request.getEmail()); // [cite: 908]
            throw e; // [cite: 908]
        }

        try {
            List<User> admins = userRepository.findAllByRoles_Name(UserRole.ADMIN); // [cite: 908]
            for (User admin : admins) { //
                if (admin.getFcmToken() != null && !admin.getFcmToken().isEmpty()) { //
                    String locationName = savedUser.getPartnerDetail() != null ? //
                            savedUser.getPartnerDetail().getLocationName() : "N/A"; // [cite: 910]
                    notificationService.sendNotification(
                            admin.getFcmToken(), //
                            "🆕 Pendaftaran Mitra Baru", //
                            "Mitra '" + locationName + "' telah mendaftar dan menunggu verifikasi.", // [cite: 911]
                            Map.of("partnerId", savedUser.getId(), "screen", "PartnerVerification") //
                    ); // [cite: 912]
                }
            }
        } catch (Exception e) {
            System.err.println("Gagal mengirim notifikasi pendaftaran mitra ke admin: " + e.getMessage()); // [cite: 912]
        }

        return mapToRegisterResponse(savedUser); // [cite: 913]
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

        if (score < 15) {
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
}