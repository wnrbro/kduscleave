package com.kdusc.leave;

public class StudentUser extends User {
    private final String intakeNumber;
    private final String registrationNumber;
    private final String phoneNumber;

    public StudentUser(String username, String password, String role, String fullName,
                       String intakeNumber, String registrationNumber, String phoneNumber) {
        super(username, password, role, fullName);
        this.intakeNumber = intakeNumber;
        this.registrationNumber = registrationNumber;
        this.phoneNumber = phoneNumber;
    }

    public String getIntakeNumber() {
        return intakeNumber;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
}
