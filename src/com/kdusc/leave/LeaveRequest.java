package com.kdusc.leave;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Locale;

public class LeaveRequest {
    private final int id;
    private final String studentUsername;
    private final String intakeNumber;
    private final String nameWithInitials;
    private final String registrationNumber;
    private final String reason;
    private final String phoneNumber;
    private final String leavingPeriodAddress;
    private final LocalDate submittedDate;
    private final String weekKey;
    private boolean hodApproved;
    private boolean troopApproved;
    private String status;

    public LeaveRequest(int id, String studentUsername, String intakeNumber, String nameWithInitials,
                        String registrationNumber, String reason, String phoneNumber,
                        String leavingPeriodAddress, LocalDate submittedDate) {
        this.id = id;
        this.studentUsername = studentUsername;
        this.intakeNumber = intakeNumber;
        this.nameWithInitials = nameWithInitials;
        this.registrationNumber = registrationNumber;
        this.reason = reason;
        this.phoneNumber = phoneNumber;
        this.leavingPeriodAddress = leavingPeriodAddress;
        this.submittedDate = submittedDate;
        this.weekKey = buildWeekKey(submittedDate);
        this.status = "Processing";
    }

    private String buildWeekKey(LocalDate date) {
        WeekFields weekFields = WeekFields.of(Locale.getDefault());
        int week = date.get(weekFields.weekOfWeekBasedYear());
        return date.getYear() + "-W" + week;
    }

    public boolean isApproved() {
        return hodApproved && troopApproved;
    }

    public void updateApproval(String role, boolean approved) {
        if ("Head of Department".equals(role)) {
            hodApproved = approved;
        } else if ("Troop Commander".equals(role)) {
            troopApproved = approved;
        }

        if (!hodApproved && !troopApproved) {
            status = "Not Approved";
        } else if (hodApproved && troopApproved) {
            status = "Approved";
        } else {
            status = "Processing";
        }
    }

    public int getId() {
        return id;
    }

    public String getStudentUsername() {
        return studentUsername;
    }

    public String getIntakeNumber() {
        return intakeNumber;
    }

    public String getNameWithInitials() {
        return nameWithInitials;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getReason() {
        return reason;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getLeavingPeriodAddress() {
        return leavingPeriodAddress;
    }

    public LocalDate getSubmittedDate() {
        return submittedDate;
    }

    public String getWeekKey() {
        return weekKey;
    }

    public boolean isHodApproved() {
        return hodApproved;
    }

    public boolean isTroopApproved() {
        return troopApproved;
    }

    public String getStatus() {
        return status;
    }
}
