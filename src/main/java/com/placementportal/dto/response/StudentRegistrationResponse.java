
package com.placementportal.dto.response;

public class StudentRegistrationResponse {

    private Long studentId;

    private String fullName;

    private String email;

    private String collegeName;

    private String message;

    public StudentRegistrationResponse() {
    }

    public StudentRegistrationResponse(
            Long studentId,
            String fullName,
            String email,
            String collegeName,
            String message
    ) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.email = email;
        this.collegeName = collegeName;
        this.message = message;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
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

    public String getCollegeName() {
        return collegeName;
    }

    public void setCollegeName(String collegeName) {
        this.collegeName = collegeName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
// Generate getters and setters using IntelliJ
}
