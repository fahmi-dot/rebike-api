package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.request.ChangePasswordRequest;
import com.doaibu.rebikeapi.dto.request.UpdateFcmTokenRequest;
import com.doaibu.rebikeapi.dto.request.UpdateUserProfileRequest;
import com.doaibu.rebikeapi.dto.response.PartnerDetailResponse;
import com.doaibu.rebikeapi.dto.response.UserResponse;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.UserService;
import com.doaibu.rebikeapi.util.ResponseUtil;
import com.doaibu.rebikeapi.util.TokenHolder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping(Endpoint.USER)
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final TokenHolder tokenHolder;
    private final UserRepository userRepository;

    @PatchMapping("/password")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        String username = tokenHolder.getUsername();
        userService.changePassword(username, request);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Password changed successfully",
                null);
    }

    @PutMapping(value = "/profile", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<?> updateProfile(@RequestParam("firstName") String firstName,
                                           @RequestParam("lastName") String lastName,
                                           @RequestParam("phoneNumber") String phoneNumber,
                                           @RequestPart(value = "file", required = false) MultipartFile file) {
        userService.updateProfile(firstName, lastName, phoneNumber, file);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Profile updated successfully",
                null);
    }

    @PutMapping("/fcm-token")
    public ResponseEntity<Void> updateFcmToken(@RequestBody UpdateFcmTokenRequest request) {
        userService.updateFcmToken(request);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/expo-token")
    public ResponseEntity<String> updateExpoToken(@PathVariable String id, @RequestBody Map<String, String> body) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setExpoPushToken(body.get("token"));
        userRepository.save(user);
        return ResponseEntity.ok("Expo push token updated");
    }

}