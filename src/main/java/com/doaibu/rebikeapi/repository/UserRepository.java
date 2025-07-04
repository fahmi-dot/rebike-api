package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.doaibu.rebikeapi.entity.Role;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Boolean existsByEmail(String email);

    Boolean existsByUsername(String username);

    Page<User> findByRolesIn(Set<Role> roles, Pageable pageable);

    List<User> findAllByRoles_Name(UserRole name);

    long countByRolesContaining(Role partnerRole);

    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt BETWEEN :start AND :end")
    long countNewUsersBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(u) FROM User u WHERE :role MEMBER OF u.roles AND u.createdAt BETWEEN :start AND :end")
    long countNewUsersWithRoleBetween(@Param("role") Role role, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
