package com.ecommerce.controller;

import com.ecommerce.dto.AuthResponse;
import com.ecommerce.dto.LoginRequest;
import com.ecommerce.dto.RegisterRequest;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.User;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Handles user registration and login.
 * These are the only two endpoints that are fully public (no JWT needed).
 *
 * Both endpoints return an AuthResponse containing:
 *   - token  : the JWT to use in Authorization: Bearer <token>
 *   - role   : USER or ADMIN
 *   - userId : the user's DB id
 *   - email  : the user's email
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private UserRepository userRepository;
    @Autowired private CartRepository cartRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;

    // ─── POST /api/auth/register ───────────────────────────────────────────────
    // Body: { "username":"john", "email":"john@example.com", "password":"secret",
    //         "address":"...", "phoneNumber":"..." }
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {

        // Prevent duplicate email registrations
        if (userRepository.findByEmail(request.getEmail()) != null) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Email is already registered"));
        }

        // Build and save user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // BCrypt hash
        user.setAddress(request.getAddress());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRole("USER"); // clients can never self-assign ADMIN role

        User savedUser = userRepository.save(user);

        // Auto-create an empty cart for this user
        Cart cart = new Cart();
        cart.setUser(savedUser);
        cartRepository.save(cart);

        // Issue JWT immediately so the user is logged in right after registering
        String token = jwtUtil.generateToken(
            savedUser.getEmail(),
            savedUser.getRole(),
            savedUser.getId()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new AuthResponse(token, savedUser.getRole(), savedUser.getId(), savedUser.getEmail()));
    }

    // ─── POST /api/auth/login ──────────────────────────────────────────────────
    // Body: { "email":"john@example.com", "password":"secret" }
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail());

        // Check user exists and password matches the BCrypt hash
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Invalid email or password"));
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole(), user.getId());

        return ResponseEntity.ok(
            new AuthResponse(token, user.getRole(), user.getId(), user.getEmail())
        );
    }
}
