package com.repository;

import com.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);

    boolean existsByEmail(String email);

    List<AppUser> findByActiveTrue();

    List<AppUser> findByRole(String role);

    List<AppUser> findByActive(boolean active);
}
