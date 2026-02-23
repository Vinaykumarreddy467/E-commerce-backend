package com.ecommerce.dto;

/**
 * Response body returned after successful login or register.
 * The client stores the token and sends it as:
 *   Authorization: Bearer <token>
 * on every subsequent request.
 */
public class AuthResponse {
    private String token;
    private String role;
    private Long userId;
    private String email;

    public AuthResponse(String token, String role, Long userId, String email) {
        this.token  = token;
        this.role   = role;
        this.userId = userId;
        this.email  = email;
    }

    public String getToken()  { return token; }
    public String getRole()   { return role; }
    public Long getUserId()   { return userId; }
    public String getEmail()  { return email; }
}
