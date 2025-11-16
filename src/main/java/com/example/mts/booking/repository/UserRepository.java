package com.example.mts.booking.repository;

import com.example.mts.booking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // ✅ Find user by email
    User findByEmail(String email);

    // ✅ Check if email exists (for registration validation)
    boolean existsByEmail(String email);

    // ✅ Optional return for better null handling
    Optional<User> findOptionalByEmail(String email);

    User findByName(String name);

}