package com.hospital.controller;

import com.hospital.entity.Prescription;
import com.hospital.service.PrescriptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private static final Logger logger = LoggerFactory.getLogger(PrescriptionController.class);

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    // Create new prescription (Doctors only)
    @PostMapping
    public ResponseEntity<?> createPrescription(@Valid @RequestBody Prescription prescription) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String doctorEmail = userDetails.getUsername();

            prescription.setDoctorEmail(doctorEmail);
            Prescription created = prescriptionService.createPrescription(prescription);

            logger.info("Prescription created by doctor: {} for patient: {}", doctorEmail,
                    prescription.getPatientEmail());
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            logger.error("Error creating prescription: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to create prescription: " + e.getMessage());
        }
    }

    // Update prescription (Doctors only)
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePrescription(@PathVariable String id,
            @Valid @RequestBody Prescription prescription) {
        try {
            Prescription updated = prescriptionService.updatePrescription(id, prescription);
            logger.info("Prescription updated with ID: {}", id);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            logger.error("Error updating prescription: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to update prescription: " + e.getMessage());
        }
    }

    // Get prescription by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getPrescriptionById(@PathVariable String id) {
        try {
            Prescription prescription = prescriptionService.getPrescriptionById(id);
            return ResponseEntity.ok(prescription);
        } catch (Exception e) {
            logger.error("Error fetching prescription: ", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Prescription not found: " + e.getMessage());
        }
    }

    // Get prescriptions for a patient
    @GetMapping("/patient/{patientEmail}")
    public ResponseEntity<?> getPatientPrescriptions(@PathVariable String patientEmail) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String currentUserEmail = userDetails.getUsername();

            // Allow access if user is the patient or has doctor/admin role
            boolean hasAccess = currentUserEmail.equals(patientEmail) ||
                    authentication.getAuthorities().stream()
                            .anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR") ||
                                    a.getAuthority().equals("ROLE_ADMIN"));

            if (!hasAccess) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Access denied. You can only view your own prescriptions.");
            }

            List<Prescription> prescriptions = prescriptionService.getPatientPrescriptions(patientEmail);
            return ResponseEntity.ok(prescriptions);
        } catch (Exception e) {
            logger.error("Error fetching patient prescriptions: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to fetch prescriptions: " + e.getMessage());
        }
    }

    // Get prescriptions by appointment ID
    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<?> getPrescriptionByAppointment(@PathVariable String appointmentId) {
        try {
            Prescription prescription = prescriptionService.getPrescriptionByAppointmentId(appointmentId);
            if (prescription == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No prescription found for this appointment");
            }
            return ResponseEntity.ok(prescription);
        } catch (Exception e) {
            logger.error("Error fetching prescription by appointment: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to fetch prescription: " + e.getMessage());
        }
    }

    // Delete prescription (Doctors and Admins only)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePrescription(@PathVariable String id) {
        try {
            prescriptionService.deletePrescription(id);
            return ResponseEntity.ok("Prescription deleted successfully");
        } catch (Exception e) {
            logger.error("Error deleting prescription: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to delete prescription: " + e.getMessage());
        }
    }
}
