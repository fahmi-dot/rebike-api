// be-rebike/src/main/java/com/doaibu/rebikeapi/service/impl/UserDetailsServiceImpl.java
package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("DEBUG UserDetailsService: Attempting to load user by username: " + username); // Tambahkan ini
        UserDetails user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    System.err.println("DEBUG UserDetailsService: User '" + username + "' NOT found in database."); // Tambahkan ini
                    return new UsernameNotFoundException("Username not found");
                });
        System.out.println("DEBUG UserDetailsService: User '" + username + "' FOUND. Roles: " + user.getAuthorities()); // Tambahkan ini
        return user;
    }
}