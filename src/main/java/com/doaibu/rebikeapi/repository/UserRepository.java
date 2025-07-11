package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.response.AdminPartnerResponse;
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

    Optional<User> findByFirstName(String firstName);

    Optional<User> findByLastName(String lastName);

    Boolean existsByEmail(String email);

    Boolean existsByUsername(String username);

    @Query("SELECT new com.doaibu.rebikeapi.dto.response.AdminPartnerResponse(" +
            "u.id, " +
            "CONCAT(u.firstName, ' ', u.lastName), " +
            "u.email, " +
            "p.locationName, " +
            "size(u.ownedBikes), " +
            "p.isVerified) " +
            "FROM User u JOIN u.partnerDetail p WHERE :role MEMBER OF u.roles")
    Page<AdminPartnerResponse> findAllPartnersWithBikeCount(@Param("role") Role role, Pageable pageable);

    List<User> findAllByRoles_Name(UserRole name);

    long countByRolesContaining(Role partnerRole);

    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt BETWEEN :start AND :end")
    long countNewUsersBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(u) FROM User u WHERE :role MEMBER OF u.roles AND u.createdAt BETWEEN :start AND :end")
    long countNewUsersWithRoleBetween(@Param("role") Role role, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
