package com.ecommerce.dto;

/**
 * Request body for POST /api/auth/register
 */
public class RegisterRequest {
    private String username;
    private String email;
    private String password;
    private String address;
    private String phoneNumber;
    // role is NOT accepted from client — always defaults to "USER"

    public String getUsername()    { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail()       { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword()    { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getAddress()     { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
}
