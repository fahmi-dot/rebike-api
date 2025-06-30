package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.doaibu.rebikeapi.entity.Role;

import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Boolean existsByEmail(String email);

    Page<User> findByRolesIn(Set<Role> roles, Pageable pageable);

    Optional<User> findByResetPasswordToken(String token);
}
