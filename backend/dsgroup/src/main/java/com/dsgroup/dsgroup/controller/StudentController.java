
package com.dsgroup.dsgroup.controller;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dsgroup.dsgroup.entity.Enquiry;
import com.dsgroup.dsgroup.entity.Student;
import com.dsgroup.dsgroup.repository.EnquiryRepository;
import com.dsgroup.dsgroup.repository.StudentRepository;
import com.dsgroup.dsgroup.service.EmailService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository studentRepository;
    private final EnquiryRepository enquiryRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final boolean mailEnabled;

    private final SecureRandom secureRandom = new SecureRandom();

    public StudentController(
            StudentRepository studentRepository,
            EnquiryRepository enquiryRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            @Value("${app.mail.enabled:false}") boolean mailEnabled) {

        this.studentRepository = studentRepository;
        this.enquiryRepository = enquiryRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.mailEnabled = mailEnabled;
    }

    // ADMIN: CREATE STUDENT ACCOUNT
    @PostMapping("/admin/create/{enquiryId}")
    @Transactional
    public ResponseEntity<?> createStudentAccount(
            @PathVariable Long enquiryId) {

        Enquiry enquiry = enquiryRepository.findById(enquiryId)
                .orElse(null);

        if (enquiry == null) {
            return ResponseEntity.notFound().build();
        }

        if (studentRepository.existsByEnquiry_Id(enquiryId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "message",
                            "Student account already exists."));
        }

        String receiverEmail = enquiry.getEmail();

        if (receiverEmail == null || receiverEmail.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Student email address is missing."));
        }

        String studentId = "DS" +
                String.format("%06d", enquiryId);

        String temporaryPassword = generateTemporaryPassword();

        Student student = new Student();

        student.setStudentId(studentId);
        student.setPasswordHash(
                passwordEncoder.encode(temporaryPassword));
        student.setMustChangePassword(true);
        student.setActive(true);
        student.setEnquiry(enquiry);
        student.setEmailStatus("PENDING");

        studentRepository.saveAndFlush(student);

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("studentId", studentId);
        result.put("temporaryPassword", temporaryPassword);
        result.put("email", receiverEmail);

        // Gmail setup is currently disabled
        if (!mailEnabled) {

            result.put("message",
                    "Student account created. Email setup is pending.");

            result.put("emailStatus", "PENDING");

            return ResponseEntity.ok(result);
        }

        // Send email only when Gmail is enabled
        try {

            emailService.sendStudentCredentials(
                    receiverEmail,
                    enquiry.getStudentName(),
                    studentId,
                    temporaryPassword,
                    enquiry.getCourse());

            student.setEmailStatus("SENT");
            student.setEmailSentAt(LocalDateTime.now());

            studentRepository.save(student);

            result.put("message",
                    "Student account created and email sent.");

            result.put("emailStatus", "SENT");

            return ResponseEntity.ok(result);

        } catch (Exception error) {

            student.setEmailStatus("FAILED");
            studentRepository.save(student);

            result.put("message",
                    "Account created, but email could not be sent.");

            result.put("emailStatus", "FAILED");

            return ResponseEntity.ok(result);
        }
    }

    // ADMIN: VIEW ALL STUDENT ACCOUNTS
    @GetMapping("/admin/accounts")
    @Transactional(readOnly = true)
    public ResponseEntity<?> getAllStudentAccounts() {

        List<Student> students = studentRepository.findAll();

        List<Map<String, Object>> accounts = new ArrayList<>();

        for (Student student : students) {

            Enquiry enquiry = student.getEnquiry();

            Map<String, Object> account = new LinkedHashMap<>();

            account.put("studentId", student.getStudentId());
            account.put("studentName", enquiry.getStudentName());
            account.put("email", enquiry.getEmail());
            account.put("course", enquiry.getCourse());
            account.put("emailStatus",
                    student.getEmailStatus() == null
                            ? "PENDING"
                            : student.getEmailStatus());
            account.put("emailSentAt", student.getEmailSentAt());

            accounts.add(account);
        }

        return ResponseEntity.ok(accounts);
    }

    // ADMIN: RESEND EMAIL WITH NEW TEMPORARY PASSWORD
    @PostMapping("/admin/resend/{studentId}")
    @Transactional
    public ResponseEntity<?> resendStudentCredentials(
            @PathVariable String studentId) {

        if (!mailEnabled) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "message",
                            "Email sending is currently disabled."));

        }

        Student student = studentRepository
                .findByStudentId(studentId)
                .orElse(null);

        if (student == null) {
            return ResponseEntity.notFound().build();
        }

        Enquiry enquiry = student.getEnquiry();

        String receiverEmail = enquiry.getEmail();

        if (receiverEmail == null || receiverEmail.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Student email address is missing."));
        }

        String temporaryPassword = generateTemporaryPassword();

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("studentId", student.getStudentId());
        result.put("email", receiverEmail);

        // Send first. Do not change the old password if sending fails.
        try {

            emailService.sendStudentCredentials(
                    receiverEmail,
                    enquiry.getStudentName(),
                    student.getStudentId(),
                    temporaryPassword,
                    enquiry.getCourse());

            // Update password only after successful email sending
            student.setPasswordHash(
                    passwordEncoder.encode(temporaryPassword));

            student.setMustChangePassword(true);
            student.setEmailStatus("SENT");
            student.setEmailSentAt(LocalDateTime.now());

            studentRepository.save(student);

            result.put("message",
                    "New temporary password emailed successfully.");

            result.put("emailStatus", "SENT");

            return ResponseEntity.ok(result);

        } catch (Exception error) {

            student.setEmailStatus("FAILED");
            studentRepository.save(student);

            result.put("message",
                    "Email sending failed. Previous password remains unchanged.");

            result.put("emailStatus", "FAILED");

            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(result);
        }
    }

    // GENERATE TEMPORARY PASSWORD
    private String generateTemporaryPassword() {

        String characters =
                "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789@#";

        StringBuilder password = new StringBuilder();

        for (int i = 0; i < 12; i++) {
            password.append(
                    characters.charAt(
                            secureRandom.nextInt(characters.length())));
        }

        return password.toString();
    }

    // STUDENT LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> studentLogin(
            @RequestBody Map<String, String> request,
            HttpSession session) {

        String studentId = request.get("studentId");
        String password = request.get("password");

        if (studentId == null || password == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Enter Student ID and password."));
        }

        Student student = studentRepository
                .findByStudentId(studentId.trim())
                .orElse(null);

        if (student == null ||
                !student.isActive() ||
                !passwordEncoder.matches(
                        password, student.getPasswordHash())) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "message",
                            "Invalid Student ID or password."));
        }

        session.setAttribute("studentId", student.getStudentId());
        session.setAttribute("studentLoggedIn", true);

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("message", "Login successful.");
        result.put("studentId", student.getStudentId());
        result.put("mustChangePassword",
                student.isMustChangePassword());

        return ResponseEntity.ok(result);
    }

    // STUDENT PROFILE
    @GetMapping("/profile")
    @Transactional(readOnly = true)
    public ResponseEntity<?> getProfile(HttpSession session) {

        Student student = getLoggedInStudent(session);

        if (student == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first."));
        }

        Enquiry enquiry = student.getEnquiry();

        Map<String, Object> profile = new LinkedHashMap<>();

        profile.put("studentId", student.getStudentId());
        profile.put("studentName", enquiry.getStudentName());
        profile.put("fatherName", enquiry.getFatherName());
        profile.put("mobileNumber", enquiry.getMobileNumber());
        profile.put("whatsapp", enquiry.getWhatsapp());
        profile.put("email", enquiry.getEmail());
        profile.put("qualification", enquiry.getQualification());
        profile.put("course", enquiry.getCourse());
        profile.put("address", enquiry.getAddress());

        return ResponseEntity.ok(profile);
    }

    // STUDENT: VIEW OWN ADMISSION ENQUIRY
    @GetMapping("/my-enquiry")
    @Transactional(readOnly = true)
    public ResponseEntity<?> getMyEnquiry(HttpSession session) {

        Student student = getLoggedInStudent(session);

        if (student == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first."));
        }

        Enquiry enquiry = student.getEnquiry();

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("enquiryId", enquiry.getId());
        result.put("studentName", enquiry.getStudentName());
        result.put("course", enquiry.getCourse());
        result.put("mode", enquiry.getMode());
        result.put("message", enquiry.getMessage());
        result.put("admissionStatus", enquiry.getAdmissionStatus());

        return ResponseEntity.ok(result);
    }

    // STUDENT: CHANGE PASSWORD
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody Map<String, String> request,
            HttpSession session) {

        Student student = getLoggedInStudent(session);

        if (student == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first."));
        }

        String currentPassword = request.get("currentPassword");
        String newPassword = request.get("newPassword");

        if (currentPassword == null || newPassword == null ||
                !passwordEncoder.matches(
                        currentPassword, student.getPasswordHash())) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Current password is incorrect."));
        }

        if (newPassword.length() < 8) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "New password must be at least 8 characters."));
        }

        student.setPasswordHash(
                passwordEncoder.encode(newPassword));

        student.setMustChangePassword(false);

        studentRepository.save(student);

        return ResponseEntity.ok(
                Map.of("message", "Password changed successfully."));
    }

    // STUDENT LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<?> studentLogout(HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok(
                Map.of("message", "Logged out successfully."));
    }

    // FIND LOGGED-IN STUDENT
    private Student getLoggedInStudent(HttpSession session) {

        Object loggedIn = session.getAttribute("studentLoggedIn");
        Object studentId = session.getAttribute("studentId");

        if (!Boolean.TRUE.equals(loggedIn) ||
                studentId == null) {
            return null;
        }

        return studentRepository
                .findByStudentId(studentId.toString())
                .filter(Student::isActive)
                .orElse(null);
    }
}
