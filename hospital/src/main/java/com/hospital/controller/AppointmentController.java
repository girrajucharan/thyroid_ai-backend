package com.hospital.controller;

import com.hospital.dto.request.AppointmentRequest;
import com.hospital.dto.response.AppointmentResponse;
import com.hospital.security.SecurityUtil;
import com.hospital.service.AppointmentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentController.class);

    private final AppointmentService appointmentService;
    private final SecurityUtil securityUtil;

    public AppointmentController(AppointmentService appointmentService, SecurityUtil securityUtil) {
        this.appointmentService = appointmentService;
        this.securityUtil = securityUtil;
    }

    // Book a new appointment (with optional file attachments)
    @PostMapping("/book")
    public ResponseEntity<?> bookAppointment(
            @RequestParam("doctorId") String doctorId,
            @RequestParam("appointmentDate") String appointmentDate,
            @RequestParam("timeSlot") String timeSlot,
            @RequestParam("reason") String reason,
            @RequestParam(value = "attachments", required = false) MultipartFile[] attachments) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String patientEmail = ((UserDetails) authentication.getPrincipal()).getUsername();

            // Create appointment request
            AppointmentRequest request = new AppointmentRequest(doctorId, appointmentDate, timeSlot, reason);

            logger.info("Booking appointment for patient: {} with {} attachments",
                    patientEmail, attachments != null ? attachments.length : 0);

            AppointmentResponse response = appointmentService.bookAppointment(request, patientEmail, attachments);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid appointment data: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error booking appointment: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while booking the appointment");
        }
    }

    // Get my appointments (for logged-in patient)
    @GetMapping("/my-appointments")
    public ResponseEntity<?> getMyAppointments() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String patientEmail = ((UserDetails) authentication.getPrincipal()).getUsername();

            List<AppointmentResponse> appointments = appointmentService.getMyAppointments(patientEmail);
            return ResponseEntity.ok(appointments);
        } catch (Exception e) {
            logger.error("Error fetching appointments: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while fetching your appointments");
        }
    }

    // Get all appointments (admin only)
    @GetMapping("/all")
    public ResponseEntity<?> getAllAppointments() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (!securityUtil.isAdmin(authentication)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Access denied. Only administrators can access this resource.");
            }

            List<AppointmentResponse> appointments = appointmentService.getAllAppointments();
            return ResponseEntity.ok(appointments);
        } catch (Exception e) {
            logger.error("Error fetching all appointments: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while fetching appointments");
        }
    }

    // Get appointment by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getAppointmentById(@PathVariable String id) {
        try {
            AppointmentResponse appointment = appointmentService.getAppointmentById(id);
            if (appointment == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Appointment not found");
            }
            return ResponseEntity.ok(appointment);
        } catch (Exception e) {
            logger.error("Error fetching appointment: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while fetching the appointment");
        }
    }

    // Cancel appointment
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelAppointment(@PathVariable String id) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String patientEmail = ((UserDetails) authentication.getPrincipal()).getUsername();

            AppointmentResponse response = appointmentService.cancelAppointment(id, patientEmail);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error cancelling appointment: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while cancelling the appointment");
        }
    }

    // Get doctor's appointments (for doctors)
    @GetMapping("/doctor/my-appointments")
    public ResponseEntity<?> getDoctorAppointments() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String doctorEmail = ((UserDetails) authentication.getPrincipal()).getUsername();

            List<AppointmentResponse> appointments = appointmentService.getDoctorAppointments(doctorEmail);
            return ResponseEntity.ok(appointments);
        } catch (Exception e) {
            logger.error("Error fetching doctor appointments: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while fetching appointments");
        }
    }

    // Update appointment status (for doctors)
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateAppointmentStatus(@PathVariable String id, @RequestBody String status) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String doctorEmail = ((UserDetails) authentication.getPrincipal()).getUsername();

            AppointmentResponse response = appointmentService.updateAppointmentStatus(id, status, doctorEmail);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error updating appointment status: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while updating appointment status");
        }
    }

    // Add consultation notes (for doctors)
    @PutMapping("/{id}/notes")
    public ResponseEntity<?> addConsultationNotes(@PathVariable String id,
            @RequestParam String consultationNotes,
            @RequestParam(required = false) String doctorAdvice) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String doctorEmail = ((UserDetails) authentication.getPrincipal()).getUsername();

            AppointmentResponse response = appointmentService.addConsultationNotes(id, consultationNotes, doctorAdvice,
                    doctorEmail);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error adding consultation notes: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while adding consultation notes");
        }
    }

    // Complete appointment (for doctors)
    @PutMapping("/{id}/complete")
    public ResponseEntity<?> completeAppointment(@PathVariable String id,
            @RequestParam(required = false) String consultationNotes,
            @RequestParam(required = false) String doctorAdvice) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String doctorEmail = ((UserDetails) authentication.getPrincipal()).getUsername();

            AppointmentResponse response = appointmentService.completeAppointment(id, consultationNotes, doctorAdvice,
                    doctorEmail);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error completing appointment: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while completing appointment");
        }
    }

    // Download appointment attachment
    @GetMapping("/{id}/attachments/{filename}")
    public ResponseEntity<?> downloadAttachment(
            @PathVariable String id,
            @PathVariable String filename) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userEmail = ((UserDetails) authentication.getPrincipal()).getUsername();

            return appointmentService.downloadAttachment(id, filename, userEmail);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error downloading attachment: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while downloading attachment");
        }
    }
}
