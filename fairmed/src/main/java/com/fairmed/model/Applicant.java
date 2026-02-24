package com.fairmed.model;

// ============================================================
// Applicant.java
// Written by: [Your Name / Team Member Name]
// Purpose: Represents a Medicaid applicant in the database.
// This is the core data object (Entity) for the system.
// Maps to the "APPLICANT" table in the H2 database.
//
// User Story: "As a Medicaid recipient, I want a simple form
// to enter my information so I can check eligibility."
// ============================================================

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "APPLICANT")
public class Applicant {

    // Primary key — auto-generated unique ID for each applicant
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Confirmation number shown to the user after submission
    // Format: FM-XXXXX
    @Column(nullable = false, unique = true)
    private String confirmationNumber;

    // Applicant's legal first name
    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must be under 50 characters")
    @Column(nullable = false)
    private String firstName;

    // Applicant's legal last name
    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name must be under 50 characters")
    @Column(nullable = false)
    private String lastName;

    // Social Security Number stored as hashed value (security)
    // We store only last 4 digits in plain text for display
    @NotBlank(message = "SSN (last 4 digits) is required")
    @Pattern(regexp = "\\d{4}", message = "Enter the last 4 digits of your SSN")
    @Column(name = "ssn_last_four", nullable = false)
    private String ssnLastFour;

    // Email for notifications
    @NotBlank(message = "Email is required")
    @Email(message = "Please enter a valid email address")
    @Column(nullable = false)
    private String email;

    // Employer name for employment verification
    @NotBlank(message = "Employer name is required")
    @Column(nullable = false)
    private String employerName;

    // Monthly work hours — must meet Medicaid work requirement (80 hrs/month)
    @NotNull(message = "Monthly hours worked is required")
    @Min(value = 0, message = "Hours cannot be negative")
    @Max(value = 744, message = "Hours cannot exceed hours in a month")
    @Column(nullable = false)
    private Integer monthlyHoursWorked;

    // Verification status: PENDING, APPROVED, DENIED
    @Column(nullable = false)
    private String status = "PENDING";

    // Timestamp of when the application was submitted
    @Column(nullable = false)
    private String submittedDate;

    // Notification sent flag
    @Column(nullable = false)
    private boolean notificationSent = false;

    // ---- Constructors ----

    public Applicant() {}

    // ---- Getters and Setters ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getConfirmationNumber() { return confirmationNumber; }
    public void setConfirmationNumber(String confirmationNumber) { this.confirmationNumber = confirmationNumber; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getSsnLastFour() { return ssnLastFour; }
    public void setSsnLastFour(String ssnLastFour) { this.ssnLastFour = ssnLastFour; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getEmployerName() { return employerName; }
    public void setEmployerName(String employerName) { this.employerName = employerName; }

    public Integer getMonthlyHoursWorked() { return monthlyHoursWorked; }
    public void setMonthlyHoursWorked(Integer monthlyHoursWorked) { this.monthlyHoursWorked = monthlyHoursWorked; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSubmittedDate() { return submittedDate; }
    public void setSubmittedDate(String submittedDate) { this.submittedDate = submittedDate; }

    public boolean isNotificationSent() { return notificationSent; }
    public void setNotificationSent(boolean notificationSent) { this.notificationSent = notificationSent; }
}
