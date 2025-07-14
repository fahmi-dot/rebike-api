
package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.request.RegisterCustomerRequest;
import com.doaibu.rebikeapi.dto.response.RegisterResponse;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.EmailService;
import com.doaibu.rebikeapi.service.RoleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleService roleService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterCustomerRequest registerRequest;
    private User user;
    private Role customerRole;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterCustomerRequest();
        registerRequest.setFirstName("Test");
        registerRequest.setLastName("User");
        registerRequest.setUsername("testuser");
        registerRequest.setEmail("testuser@example.com");
        registerRequest.setPassword("password");
        registerRequest.setPhoneNumber("1234567890");

        customerRole = new Role();
        customerRole.setName(UserRole.CUSTOMER);

        user = new User();
        user.setId("user1");
        user.setEmail("testuser@example.com");
        user.setRoles(Set.of(customerRole));
    }

    @Test
    void testRegisterCustomer_Success() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(roleService.getOrCreate(UserRole.CUSTOMER)).thenReturn(customerRole);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        RegisterResponse response = authService.registerCustomer(registerRequest);

        assertNotNull(response);
        assertEquals("user1", response.getUserID());
        assertEquals("testuser@example.com", response.getEmail());
    }

    @Test
    void testRegisterCustomer_EmailAlreadyExists() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        user.setEmailVerified(true);

        assertThrows(CustomException.ConflictException.class, () -> {
            authService.registerCustomer(registerRequest);
        });
    }

    @Test
    void testRegisterCustomer_UsernameAlreadyExists() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(userRepository.existsByUsername(anyString())).thenReturn(true);

        assertThrows(CustomException.ConflictException.class, () -> {
            authService.registerCustomer(registerRequest);
        });
    }
}
