package com.fairmed.service;

// ============================================================
// ApplicantService.java
// Written by: [Your Name / Team Member Name]
// Purpose: Business logic layer for the FairMed application.
// Handles: submission, eligibility auto-check, status lookup,
// and simulated notification tracking.
//
// Key User Stories Addressed:
// - "I want a simple form to enter my information to check eligibility"
// - "I want to check my verification status online"
// - "I want to receive a notification when my hours are verified"
// ============================================================

import com.fairmed.model.Applicant;
import com.fairmed.repository.ApplicantRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Service
public class ApplicantService {

    // Spring automatically injects the repository (Dependency Injection)
    private final ApplicantRepository applicantRepository;

    public ApplicantService(ApplicantRepository applicantRepository) {
        this.applicantRepository = applicantRepository;
    }

    // --------------------------------------------------------
    // SUBMIT APPLICATION
    // Saves a new applicant, generates a confirmation number,
    // and auto-determines eligibility based on work hours.
    //
    // Missouri Medicaid Work Requirement: 80 hours/month
    // --------------------------------------------------------
    public Applicant submitApplication(Applicant applicant) {

        // Generate a unique confirmation number (e.g., FM-7F3A2B)
        String confirmationNumber = "FM-" + UUID.randomUUID()
                .toString()
                .substring(0, 6)
                .toUpperCase();
        applicant.setConfirmationNumber(confirmationNumber);

        // Record submission date (today's date)
        applicant.setSubmittedDate(LocalDate.now().toString());

        // AUTO-VERIFY: If applicant works 80+ hours/month, auto-approve
        // Otherwise set to PENDING for manual review
        if (applicant.getMonthlyHoursWorked() >= 80) {
            applicant.setStatus("APPROVED");
            // Mark notification as queued (in a real system, email would be sent here)
            applicant.setNotificationSent(true);
        } else {
            applicant.setStatus("PENDING");
        }

        // Save to the database and return the saved entity (with generated ID)
        return applicantRepository.save(applicant);
    }

    // --------------------------------------------------------
    // CHECK STATUS
    // Looks up an applicant by their confirmation number.
    // Returns an Optional — empty if not found.
    //
    // User Story: "I want to check my verification status online"
    // --------------------------------------------------------
    public Optional<Applicant> getStatusByConfirmationNumber(String confirmationNumber) {
        return applicantRepository.findByConfirmationNumber(confirmationNumber);
    }

    // --------------------------------------------------------
    // SIMULATE NOTIFICATION (Sprint 2 Demo Feature)
    // In a production system, this would trigger an email or SMS.
    // For Sprint 2, we log a message and mark the flag.
    //
    // User Story: "I want to receive a notification when my
    // hours are successfully verified"
    // --------------------------------------------------------
    public String simulateNotification(String confirmationNumber) {
        Optional<Applicant> opt = applicantRepository.findByConfirmationNumber(confirmationNumber);
        if (opt.isPresent()) {
            Applicant applicant = opt.get();
            if ("APPROVED".equals(applicant.getStatus())) {
                applicant.setNotificationSent(true);
                applicantRepository.save(applicant);
                return "Notification sent to " + applicant.getEmail() +
                       " — your Medicaid employment verification was approved!";
            } else {
                return "Application status is " + applicant.getStatus() +
                       ". Notification will be sent once approved.";
            }
        }
        return "Confirmation number not found.";
    }
}
