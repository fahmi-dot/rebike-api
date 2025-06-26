package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.dto.request.LoginRequest;
import com.doaibu.rebikeapi.dto.request.RegisterLesseeRequest;
import com.doaibu.rebikeapi.dto.request.RegisterLessorRequest;
import com.doaibu.rebikeapi.dto.response.LoginLesseeResponse;
import com.doaibu.rebikeapi.service.UserService;
import com.doaibu.rebikeapi.util.ResponseUtil;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(Endpoint.AUTH)
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register/lessee")
    public ResponseEntity<?> registerLessee(@Valid @RequestBody RegisterLesseeRequest registerLesseeRequest) {
        String result = userService.registerLessee(registerLesseeRequest);

        return ResponseUtil.response(
                (result.equals("Success")) ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST,
                (result.equals("Success")) ? "Register as a Lessee successful" : "Register failed",
                result
        );
    }

    @PostMapping("/register/lessor")
    public ResponseEntity<?> registerLessor(@Valid @RequestBody RegisterLessorRequest registerLessorRequest) {
        String result = userService.registerLessor(registerLessorRequest);

        return ResponseUtil.response(
                (result.equals("Success")) ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST,
                (result.equals("Success")) ? "Register as a Lessor successful" : "Register failed",
                result
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        LoginLesseeResponse authResponse = userService.login(loginRequest);

        if (authResponse != null) {
            return ResponseUtil.response(
                    HttpStatus.OK,
                    "Login successful",
                    authResponse
            );
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

}