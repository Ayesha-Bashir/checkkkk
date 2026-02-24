package com.fairmed.repository;

// ============================================================
// ApplicantRepository.java
// Written by: [Your Name / Team Member Name]
// Purpose: Data access layer for the Applicant entity.
// Spring Data JPA auto-generates SQL queries based on
// method names — no SQL code needed.
//
// User Story: "As a developer, I want access to up-to-date
// data model diagrams so I can design and optimize queries."
// ============================================================

import com.fairmed.model.Applicant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApplicantRepository extends JpaRepository<Applicant, Long> {

    // Find an applicant by their unique confirmation number
    // Used on the Status Check page (User Story: check verification status)
    Optional<Applicant> findByConfirmationNumber(String confirmationNumber);

    // Find by email — used to check for duplicate submissions
    Optional<Applicant> findByEmail(String email);
}
