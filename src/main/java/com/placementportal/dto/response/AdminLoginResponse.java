
package com.placementportal.dto.response;

public class AdminLoginResponse {

    private Long adminId;
    private String fullName;
    private String email;
    private String token;
    private String role;
    private String message;

    // Default constructor
    public AdminLoginResponse() {
    }

    // Parameterized constructor
    public AdminLoginResponse(
            Long adminId,
            String fullName,
            String email,
            String token,
            String role,
            String message) {

        this.adminId = adminId;
        this.fullName = fullName;
        this.email = email;
        this.token = token;
        this.role = role;
        this.message = message;
    }

    // Getters and Setters

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
