package com.example.mts.booking.service;

import com.example.mts.booking.entity.User;
import com.example.mts.booking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Save user (Signup)
    public User saveUser(User user) {

        // Check email already exists
        if (userRepo.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered: " + user.getEmail());
        }

        // Default role
        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            user.setRole("USER"); // DON'T add ROLE_
        }

        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepo.save(user);
    }

    // Fetch user by email
    public User getUserByEmail(String email) {
        return userRepo.findByEmail(email);
    }

    // Load user for Spring Security
    @Override
    public UserDetails loadUserByUsername(String input) throws UsernameNotFoundException {

        // 1️⃣ Try login using email
        User user = userRepo.findByEmail(input);

        // 2️⃣ If not found, try login by name
        if (user == null) {
            user = userRepo.findByName(input);
        }

        // 3️⃣ If still not found → invalid credentials
        if (user == null) {
            throw new UsernameNotFoundException("User not found with email or name: " + input);
        }

        // 4️⃣ Return Spring Security UserDetails
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail()) // email becomes principal internally
                .password(user.getPassword())
                .roles(user.getRole())
                .build();
    }
}
