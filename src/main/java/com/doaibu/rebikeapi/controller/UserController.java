package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.dto.request.ChangePasswordRequest;
import com.doaibu.rebikeapi.dto.request.UpdateFcmTokenRequest;
import com.doaibu.rebikeapi.dto.request.UpdateUserProfileRequest;
import com.doaibu.rebikeapi.service.UserService;
import com.doaibu.rebikeapi.util.ResponseUtil;
import com.doaibu.rebikeapi.util.TokenHolder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(Endpoint.USER)
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final TokenHolder tokenHolder;

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        String username = tokenHolder.getUsername();
        userService.changePassword(username, request);
        return ResponseUtil.response(
                HttpStatus.OK,
                "Password changed successfully",
                null);
    }

    @PutMapping("/update-profile")
    public ResponseEntity<?> updateProfile(@Valid @RequestBody UpdateUserProfileRequest request, MultipartFile file) {
        userService.updateProfile(request, file);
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
}