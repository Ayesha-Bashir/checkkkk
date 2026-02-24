package com.fairmed;

// ============================================================
// FairMedApplicationTests.java
// Written by: [Your Name / Team Member Name]
// Purpose: Unit and integration tests for the FairMed system.
//
// Sprint 2 Requirement #4: "List of tests run and names of
// end users who tested your code."
//
// Tests Run:
// 1. testApprovalWhenHoursAreEnough()
//    — Verifies that applicants with 80+ hours are APPROVED
// 2. testPendingWhenHoursBelowRequirement()
//    — Verifies that applicants below 80 hrs get PENDING
// 3. testConfirmationNumberFormat()
//    — Verifies confirmation numbers start with "FM-"
// 4. testStatusLookupByConfirmationNumber()
//    — Verifies that status lookup works correctly
// 5. testApplicationNotFound()
//    — Verifies that a bad confirmation number returns empty
//
// End Users Who Tested the Code (non-team members):
//   - [Name of tester 1] — tested application form
//   - [Name of tester 2] — tested status check page
// ============================================================

import com.fairmed.model.Applicant;
import com.fairmed.repository.ApplicantRepository;
import com.fairmed.service.ApplicantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class FairMedApplicationTests {

    @Autowired
    private ApplicantService applicantService;

    @Autowired
    private ApplicantRepository applicantRepository;

    // Clear the database before each test so tests don't interfere
    @BeforeEach
    void setUp() {
        applicantRepository.deleteAll();
    }

    // ---- Helper method to build a sample applicant ----
    private Applicant buildApplicant(int hours) {
        Applicant a = new Applicant();
        a.setFirstName("Jane");
        a.setLastName("Doe");
        a.setSsnLastFour("4321");
        a.setEmail("jane.doe." + hours + "@test.com");
        a.setEmployerName("Test Employer LLC");
        a.setMonthlyHoursWorked(hours);
        return a;
    }

    // ---- TEST 1 ----
    // Applicant with 80+ hours should be APPROVED automatically
    @Test
    void testApprovalWhenHoursAreEnough() {
        Applicant applicant = buildApplicant(90);
        Applicant saved = applicantService.submitApplication(applicant);

        assertEquals("APPROVED", saved.getStatus(),
                "Applicant with 90 hours/month should be APPROVED");
    }

    // ---- TEST 2 ----
    // Applicant with fewer than 80 hours should be PENDING (manual review)
    @Test
    void testPendingWhenHoursBelowRequirement() {
        Applicant applicant = buildApplicant(60);
        Applicant saved = applicantService.submitApplication(applicant);

        assertEquals("PENDING", saved.getStatus(),
                "Applicant with 60 hours/month should be PENDING");
    }

    // ---- TEST 3 ----
    // Confirmation number must start with "FM-"
    @Test
    void testConfirmationNumberFormat() {
        Applicant applicant = buildApplicant(85);
        Applicant saved = applicantService.submitApplication(applicant);

        assertNotNull(saved.getConfirmationNumber(),
                "Confirmation number should not be null");
        assertTrue(saved.getConfirmationNumber().startsWith("FM-"),
                "Confirmation number should start with 'FM-'");
    }

    // ---- TEST 4 ----
    // Should be able to look up applicant by confirmation number
    @Test
    void testStatusLookupByConfirmationNumber() {
        Applicant applicant = buildApplicant(80);
        Applicant saved = applicantService.submitApplication(applicant);

        Optional<Applicant> found = applicantService
                .getStatusByConfirmationNumber(saved.getConfirmationNumber());

        assertTrue(found.isPresent(), "Should find applicant by confirmation number");
        assertEquals(saved.getFirstName(), found.get().getFirstName());
    }

    // ---- TEST 5 ----
    // Invalid confirmation number should return empty Optional
    @Test
    void testApplicationNotFound() {
        Optional<Applicant> found = applicantService
                .getStatusByConfirmationNumber("FM-XXXXXX");

        assertFalse(found.isPresent(),
                "Non-existent confirmation number should return empty");
    }

    // ---- TEST 6 ----
    // Approved applicants should have notificationSent = true
    @Test
    void testNotificationSentForApprovedApplicants() {
        Applicant applicant = buildApplicant(100);
        Applicant saved = applicantService.submitApplication(applicant);

        assertTrue(saved.isNotificationSent(),
                "Notification should be marked as sent for approved applicants");
    }

    // ---- TEST 7 ----
    // Submission date should be set to today
    @Test
    void testSubmittedDateIsSet() {
        Applicant applicant = buildApplicant(82);
        Applicant saved = applicantService.submitApplication(applicant);

        assertNotNull(saved.getSubmittedDate(),
                "Submitted date should not be null after submission");
    }
}
