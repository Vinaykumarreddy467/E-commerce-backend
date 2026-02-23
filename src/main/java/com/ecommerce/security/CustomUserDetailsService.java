package com.ecommerce.security;

import com.ecommerce.entity.User;
import com.ecommerce.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Tells Spring Security how to load a user from the database.
 * Used internally by the JWT filter to verify the token's email
 * still corresponds to an existing user.
 *
 * The "username" Spring Security refers to is actually the user's email
 * in this application.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new UsernameNotFoundException("User not found with email: " + email);
        }

        // Spring Security requires a "ROLE_" prefix for role-based access control
        String roleWithPrefix = "ROLE_" + user.getRole(); // e.g. "ROLE_USER" or "ROLE_ADMIN"

        return org.springframework.security.core.userdetails.User
            .withUsername(user.getEmail())
            .password(user.getPassword())           // already BCrypt-hashed in DB
            .authorities(List.of(new SimpleGrantedAuthority(roleWithPrefix)))
            .build();
    }
}
