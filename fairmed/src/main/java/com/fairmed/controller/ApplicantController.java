package com.fairmed.controller;

// ============================================================
// ApplicantController.java
// Written by: [Your Name / Team Member Name]
// Purpose: Web controller — handles HTTP requests from the
// browser, calls the service layer, and returns HTML views.
//
// Routes:
//   GET  /           → Home page
//   GET  /apply      → Show application form
//   POST /apply      → Submit application form
//   GET  /status     → Show status lookup page
//   POST /status     → Look up status by confirmation number
//   GET  /confirmation → Show confirmation page after apply
// ============================================================

import com.fairmed.model.Applicant;
import com.fairmed.service.ApplicantService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class ApplicantController {

    private final ApplicantService applicantService;

    // Spring injects the service automatically
    public ApplicantController(ApplicantService applicantService) {
        this.applicantService = applicantService;
    }

    // --------------------------------------------------------
    // HOME PAGE — displays navigation options
    // --------------------------------------------------------
    @GetMapping("/")
    public String home() {
        // Returns src/main/resources/templates/index.html
        return "index";
    }

    // --------------------------------------------------------
    // SHOW APPLICATION FORM
    // User Story: "I want a simple form to enter my information"
    // Dyslexia-friendly: large text, clear labels, minimal clutter
    // --------------------------------------------------------
    @GetMapping("/apply")
    public String showApplyForm(Model model) {
        // Adds a blank Applicant object that Thymeleaf binds form fields to
        model.addAttribute("applicant", new Applicant());
        return "apply";
    }

    // --------------------------------------------------------
    // SUBMIT APPLICATION FORM
    // Validates input, calls service, redirects to confirmation
    // --------------------------------------------------------
    @PostMapping("/apply")
    public String submitApplyForm(
            @Valid @ModelAttribute("applicant") Applicant applicant,
            BindingResult bindingResult,
            Model model) {

        // If validation errors exist, re-show the form with error messages
        if (bindingResult.hasErrors()) {
            return "apply";
        }

        // Submit through the service layer (business logic lives there)
        Applicant saved = applicantService.submitApplication(applicant);

        // Pass confirmation data to the confirmation page
        model.addAttribute("confirmationNumber", saved.getConfirmationNumber());
        model.addAttribute("status", saved.getStatus());
        model.addAttribute("firstName", saved.getFirstName());

        return "confirmation";
    }

    // --------------------------------------------------------
    // SHOW STATUS CHECK PAGE
    // User Story: "I want to check my verification status online"
    // --------------------------------------------------------
    @GetMapping("/status")
    public String showStatusPage() {
        return "status";
    }

    // --------------------------------------------------------
    // PROCESS STATUS LOOKUP — user enters confirmation number
    // --------------------------------------------------------
    @PostMapping("/status")
    public String checkStatus(
            @RequestParam("confirmationNumber") String confirmationNumber,
            Model model) {

        // Trim whitespace in case user accidentally typed a space
        Optional<Applicant> result = applicantService
                .getStatusByConfirmationNumber(confirmationNumber.trim().toUpperCase());

        if (result.isPresent()) {
            Applicant applicant = result.get();
            model.addAttribute("applicant", applicant);
            model.addAttribute("found", true);
        } else {
            // Confirmation number not found
            model.addAttribute("found", false);
            model.addAttribute("confirmationNumber", confirmationNumber);
        }

        return "status";
    }
}
