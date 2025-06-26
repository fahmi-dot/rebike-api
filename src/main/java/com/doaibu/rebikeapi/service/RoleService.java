package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.repository.RoleRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RoleService {
    private final RoleRepository roleRepository;

    public Optional<Role> findByName(UserRole name) {
        return roleRepository.findByName(name);
    }

    public Role save(Role role) {
        return roleRepository.save(role);
    }

    public Role getOrCreate(UserRole name) {
        return findByName(name)
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName(name);
                    return save(role);
                });
    }
}
