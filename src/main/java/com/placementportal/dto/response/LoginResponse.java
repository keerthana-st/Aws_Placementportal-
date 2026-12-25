package com.placementportal.dto.response;

public class LoginResponse {

    private String message;
    private String token;
    private Long studentId;
    private String name;
    private String email;
    private String role;

    public LoginResponse(String message, String token, Long studentId, String name, String email) {
        this(message, token, studentId, name, email, "ROLE_STUDENT");
    }

    public LoginResponse(String message, String token, Long studentId, String name, String email, String role) {
        this.message = message;
        this.token = token;
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public String getMessage() { return message; }
    public String getToken() { return token; }
    public Long getStudentId() { return studentId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
}
