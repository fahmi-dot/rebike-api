package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.request.ChangePasswordRequest;
import com.doaibu.rebikeapi.dto.request.SuspendUserRequest;
import com.doaibu.rebikeapi.dto.request.UpdateFcmTokenRequest;
import com.doaibu.rebikeapi.dto.response.AdminPartnerResponse;
import com.doaibu.rebikeapi.dto.response.PartnerDetailResponse;
import com.doaibu.rebikeapi.dto.response.UserResponse;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.entity.Partner;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.PartnerRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.CloudinaryService;
import com.doaibu.rebikeapi.service.RoleService;
import com.doaibu.rebikeapi.service.UserService;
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

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final PartnerRepository partnerRepository;
    private final CloudinaryService cloudinaryService;
    private final TokenHolder tokenHolder;

    private final long maxSize = 5 * 1024 * 1024;

    @Override
    public PagedResponse<UserResponse> getAllUsers(Pageable pageable) {
        Page<User> userPage = userRepository.findAll(pageable);
        List<UserResponse> userResponses = userPage.getContent().stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());

        return PagedResponse.<UserResponse>builder()
                .data(userResponses)
                .page(userPage.getNumber())
                .size(userPage.getSize())
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .build();
    }

    @Override
    public UserResponse getUserByProp(String userProp) {
        User user = userRepository.findById(userProp)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));
        return mapToUserResponse(user);
    }

    @Override
    @Transactional
    public void updateUserStatus(String userId, boolean isEnabled) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("User not found."));
        user.setEnabled(isEnabled);
        userRepository.save(user);
    }

    @Override
    public UserResponse getCustomerProfile(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Customer not found."));
        if (user.getRoles().stream().noneMatch(role -> role.getName().equals(UserRole.CUSTOMER))) {
            throw new CustomException.BadRequestException("User is not a customer.");
        }
        return mapToUserResponse(user);
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .userID(user.getId())
                .username(user.getUsername())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .photoUrl(user.getPhotoUrl())
                .isNonLocked(user.isAccountNonLocked())
                .suspensionReason(user.getSuspendReason() != null ? user.getSuspendReason() : null)
                .build();
    }

    @Override
    public PartnerDetailResponse getPartnerProfile() {
        String username = tokenHolder.getUsername();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));

        if (user.getRoles().stream().noneMatch(role -> role.getName().equals(UserRole.PARTNER))) {
            throw new CustomException.BadRequestException("User is not a partner.");
        }

        Partner partnerDetails = user.getPartnerDetail();
        if (partnerDetails == null) {
            throw new CustomException.ResourceNotFoundException("Partner details not found for this user.");
        }
        return PartnerDetailResponse.builder()
                .partnerId(user.getPartnerDetail().getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .username(user.getUsername())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .photoUrl(user.getPhotoUrl())
                .isActive(user.getPartnerDetail().isActive())
                .isNonLocked(user.isAccountNonLocked())
                .suspensionReason(user.getSuspendReason() != null ? user.getSuspendReason() : null)
                .location(
                        partnerDetails.getLocation() != null ?
                        PartnerDetailResponse.LocationResponse.builder()
                                .locationName(partnerDetails.getLocationName())
                                .latitude(partnerDetails.getLocation().getY())
                                .longitude(partnerDetails.getLocation().getX())
                                .build() : null
                )
                .bankName(partnerDetails.getBankName())
                .bankAccountName(partnerDetails.getBankAccountName())
                .bankAccountNumber(partnerDetails.getBankAccountNumber())
                .isVerified(partnerDetails.isVerified())
                .build();
    }

    @Override
    public PagedResponse<AdminPartnerResponse> getAllPartners(Pageable pageable) {
        Role partnerRole = roleService.getOrCreate(UserRole.PARTNER);
        Page<AdminPartnerResponse> partnerPage = userRepository.findAllPartnersWithBikeCount(partnerRole, pageable);

        return PagedResponse.<AdminPartnerResponse>builder()
                .data(partnerPage.getContent())
                .page(partnerPage.getNumber())
                .size(partnerPage.getSize())
                .totalElements(partnerPage.getTotalElements())
                .totalPages(partnerPage.getTotalPages())
                .build();
    }

    @Override
    public AdminPartnerResponse getPartnerByProp(String partnerProp) {
        User user = userRepository.findById(partnerProp)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));
        if (user.getRoles().stream().noneMatch(role -> role.getName().equals(UserRole.PARTNER))) {
            throw new CustomException.BadRequestException("User is not a partner.");
        }
        return mapToAdminPartnerResponse(user);
    }

    @Override
    @Transactional
    public void updateProfile(String firstName, String lastName, String phoneNumber, MultipartFile file) {
        String username = tokenHolder.getUsername();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));

        if (file != null && !file.isEmpty()) {
            String fileName = file.getOriginalFilename();
            if (fileName != null && !fileName.endsWith(".jpg") && !fileName.endsWith(".jpeg") && !fileName.endsWith(".png")) {
                throw new CustomException.BadRequestException("Only JPG/PNG files are allowed.");
            }

            String url = cloudinaryService.uploadFile(file, "profile_pictures");
            user.setPhotoUrl(url);
        }

        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhoneNumber(phoneNumber);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void suspendUser(String userId, SuspendUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("User not found."));

        user.setSuspendReason( user.isAccountNonLocked() ? request.getReason() : null );
        user.setAccountNonLocked(!user.isAccountNonLocked());
        userRepository.save(user);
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
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new CustomException.BadRequestException("User not found."));
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new CustomException.BadRequestException("Old password is incorrect.");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new CustomException.BadRequestException("Confirm password does not match.");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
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