package com.ecommerce.controller;

import com.ecommerce.entity.User;
import com.ecommerce.security.JwtUtil;
import com.ecommerce.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * User profile management.
 * All endpoints here require a valid JWT (enforced in SecurityConfig).
 *
 * The userId is extracted from the JWT token — clients should not pass userId
 * in the URL for their own profile, preventing users from tampering with
 * other users' data.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired private UserService userService;
    @Autowired private JwtUtil jwtUtil;

    // ─── GET /api/users/me ─────────────────────────────────────────────────────
    // Returns the profile of the currently logged-in user
    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile(@RequestHeader("Authorization") String authHeader) {
        try {
            Long userId = extractUserIdFromHeader(authHeader);
            User user = userService.findUserById(userId);
            user.setPassword(null); // never expose password hash
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    // ─── PUT /api/users/me ─────────────────────────────────────────────────────
    // Update the currently logged-in user's profile
    // Body: { "username":"newname", "address":"...", "phoneNumber":"...", "password":"newpass" }
    @PutMapping("/me")
    public ResponseEntity<?> updateMyProfile(@RequestHeader("Authorization") String authHeader,
                                             @RequestBody User updatedUser) {
        try {
            Long userId = extractUserIdFromHeader(authHeader);
            updatedUser.setId(userId);
            User updated = userService.updateUser(updatedUser);
            updated.setPassword(null);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    // ─── DELETE /api/users/me ──────────────────────────────────────────────────
    // Delete the currently logged-in user's account
    @DeleteMapping("/me")
    public ResponseEntity<?> deleteMyAccount(@RequestHeader("Authorization") String authHeader) {
        try {
            Long userId = extractUserIdFromHeader(authHeader);
            userService.deleteUser(userId);
            return ResponseEntity.ok(Map.of("message", "Account deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    // ─── Admin: GET /api/users/{id} ────────────────────────────────────────────
    // An admin can look up any user by id
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        try {
            User user = userService.findUserById(id);
            user.setPassword(null);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    // ─── Helper ────────────────────────────────────────────────────────────────

    private Long extractUserIdFromHeader(String authHeader) {
        String token = authHeader.substring(7); // strip "Bearer "
        return jwtUtil.extractUserId(token);
    }
}
