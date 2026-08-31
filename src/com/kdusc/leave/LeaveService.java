package com.kdusc.leave;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LeaveService {
    private final Map<String, User> users = new HashMap<>();
    private final List<LeaveRequest> requests = new ArrayList<>();
    private int nextId = 1;

    public LeaveService() {
        users.put("student", new User("student", "1234", "Student", "A. Perera"));
        users.put("hod", new User("hod", "1234", "Head of Department", "Dr. N. Silva"));
        users.put("troop", new User("troop", "1234", "Troop Commander", "Capt. K. Ranasinghe"));
        users.put("gate", new User("gate", "1234", "Gate Staff", "Sgt. M. Fernando"));
    }

    public User login(String username, String password) {
        User user = users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public User registerStudent(String username, String password, String fullName,
                                String intakeNumber, String registrationNumber, String phoneNumber) {
        if (username == null || username.isBlank() || !username.matches("[A-Za-z0-9._-]{3,20}")) {
            throw new IllegalArgumentException("Username must be 3-20 characters (letters, numbers, . _ -).");
        }
        if (users.containsKey(username)) {
            throw new IllegalArgumentException("Username is already taken.");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (intakeNumber == null || intakeNumber.isBlank()) {
            throw new IllegalArgumentException("Intake number is required.");
        }
        if (registrationNumber == null || registrationNumber.isBlank()) {
            throw new IllegalArgumentException("Registration number is required.");
        }
        User user = new StudentUser(username, password, "Student", fullName.trim(),
                intakeNumber.trim(), registrationNumber.trim(), phoneNumber == null ? "" : phoneNumber.trim());
        users.put(username, user);
        return user;
    }

    public LeaveRequest submitRequest(User student, String intakeNumber, String nameWithInitials,
                                      String registrationNumber, String reason, String phoneNumber,
                                      String leavingPeriodAddress) {
        LocalDate today = LocalDate.now();
        long weekRequests = requests.stream()
                .filter(request -> request.getStudentUsername().equals(student.getUsername()))
                .filter(request -> request.getWeekKey().equals(buildWeekKey(today)))
                .count();

        if (weekRequests >= 2) {
            throw new IllegalArgumentException("A student can place only two leave requests per week.");
        }

        LeaveRequest request = new LeaveRequest(nextId++, student.getUsername(), intakeNumber, nameWithInitials,
                registrationNumber, reason, phoneNumber, leavingPeriodAddress, today);
        requests.add(request);
        return request;
    }

    public List<LeaveRequest> getAllRequests() {
        requests.sort(Comparator.comparing(LeaveRequest::getSubmittedDate).reversed());
        return new ArrayList<>(requests);
    }

    public List<LeaveRequest> getRequestsForStudent(String username) {
        return requests.stream()
                .filter(request -> request.getStudentUsername().equals(username))
                .sorted(Comparator.comparing(LeaveRequest::getSubmittedDate).reversed())
                .toList();
    }

    public long countRequestsThisWeek(String username) {
        LocalDate now = LocalDate.now();
        String key = now.getYear() + "-W" + now.get(java.time.temporal.WeekFields.of(java.util.Locale.getDefault()).weekOfWeekBasedYear());
        return requests.stream()
                .filter(request -> request.getStudentUsername().equals(username))
                .filter(request -> request.getWeekKey().equals(key))
                .count();
    }

    public List<LeaveRequest> getPendingRequestsForReview() {
        return requests.stream()
                .filter(request -> "Processing".equals(request.getStatus()))
                .sorted(Comparator.comparing(LeaveRequest::getSubmittedDate).reversed())
                .toList();
    }

    public List<LeaveRequest> getApprovedRequests() {
        return requests.stream()
                .filter(request -> "Approved".equals(request.getStatus()))
                .sorted(Comparator.comparing(LeaveRequest::getSubmittedDate).reversed())
                .toList();
    }

    public LeaveRequest getRequestById(int id) {
        return requests.stream().filter(request -> request.getId() == id).findFirst().orElse(null);
    }

    public void reviewRequest(int id, String role, boolean approved) {
        LeaveRequest request = getRequestById(id);
        if (request == null) {
            throw new IllegalArgumentException("Leave request not found.");
        }
        request.updateApproval(role, approved);
    }

    public String buildQrCode(LeaveRequest request) {
        return "KDUSC-QR:" + request.getId() + "|" + request.getRegistrationNumber() + "|" + request.getStatus();
    }

    private String buildWeekKey(LocalDate date) {
        return date.getYear() + "-W" + date.get( java.time.temporal.WeekFields.of(java.util.Locale.getDefault()).weekOfWeekBasedYear());
    }
}
