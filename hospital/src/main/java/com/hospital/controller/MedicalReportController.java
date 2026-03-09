package com.hospital.controller;

import com.hospital.dto.response.MedicalReportResponse;
import com.hospital.service.MedicalReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class MedicalReportController {

    private static final Logger logger = LoggerFactory.getLogger(MedicalReportController.class);

    @Autowired
    private MedicalReportService reportService;

    // Doctor uploads report for a patient
    @PostMapping("/upload")
    public ResponseEntity<?> uploadReport(
            @RequestParam("patientEmail") String patientEmail,
            @RequestParam("reportName") String reportName,
            @RequestParam("reportType") String reportType,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "reportDate", required = false) String reportDateStr,
            @RequestParam(value = "notes", required = false) String notes,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String doctorEmail = ((UserDetails) authentication.getPrincipal()).getUsername();

            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("Please select a file to upload");
            }

            // Validate file size (max 10MB)
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest().body("File size must not exceed 10MB");
            }

            // Parse report date
            LocalDateTime reportDate = null;
            if (reportDateStr != null && !reportDateStr.isEmpty()) {
                try {
                    reportDate = LocalDateTime.parse(reportDateStr, DateTimeFormatter.ISO_DATE_TIME);
                } catch (Exception e) {
                    // If parsing fails, use current date
                    reportDate = LocalDateTime.now();
                }
            }

            MedicalReportResponse response = reportService.uploadReport(
                    patientEmail,
                    reportName,
                    reportType,
                    description,
                    reportDate,
                    notes,
                    file,
                    doctorEmail
            );

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Validation error: ", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error uploading report: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to upload report: " + e.getMessage());
        }
    }

    // Patient gets their reports
    @GetMapping("/my-reports")
    public ResponseEntity<?> getMyReports() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String patientEmail = ((UserDetails) authentication.getPrincipal()).getUsername();

            List<MedicalReportResponse> reports = reportService.getPatientReports(patientEmail);
            return ResponseEntity.ok(reports);
        } catch (Exception e) {
            logger.error("Error fetching patient reports: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to fetch reports");
        }
    }

    // Get reports for a specific patient (for doctors and admins)
    @GetMapping("/patient/{patientEmail}")
    public ResponseEntity<?> getPatientReportsByEmail(@PathVariable String patientEmail) {
        try {
            List<MedicalReportResponse> reports = reportService.getPatientReports(patientEmail);
            return ResponseEntity.ok(reports);
        } catch (Exception e) {
            logger.error("Error fetching patient reports: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to fetch reports");
        }
    }

    // Doctor gets reports they uploaded
    @GetMapping("/doctor/uploaded")
    public ResponseEntity<?> getDoctorUploadedReports() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String doctorEmail = ((UserDetails) authentication.getPrincipal()).getUsername();

            List<MedicalReportResponse> reports = reportService.getDoctorUploadedReports(doctorEmail);
            return ResponseEntity.ok(reports);
        } catch (Exception e) {
            logger.error("Error fetching doctor reports: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to fetch reports");
        }
    }

    // Get specific report details
    @GetMapping("/{reportId}")
    public ResponseEntity<?> getReportById(@PathVariable String reportId) {
        try {
            MedicalReportResponse report = reportService.getReportById(reportId);
            return ResponseEntity.ok(report);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error fetching report: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to fetch report");
        }
    }

    // Download report file
    @GetMapping("/download/{reportId}")
    public ResponseEntity<?> downloadReport(@PathVariable String reportId) {
        try {
            MedicalReportResponse report = reportService.getReportById(reportId);
            byte[] fileData = reportService.downloadReport(reportId);

            ByteArrayResource resource = new ByteArrayResource(fileData);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + report.getFileName() + "\"")
                    .contentType(MediaType.parseMediaType(report.getFileType()))
                    .contentLength(fileData.length)
                    .body(resource);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error downloading report: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to download report");
        }
    }

    // Delete report (doctor only)
    @DeleteMapping("/{reportId}")
    public ResponseEntity<?> deleteReport(@PathVariable String reportId) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String doctorEmail = ((UserDetails) authentication.getPrincipal()).getUsername();

            boolean deleted = reportService.deleteReport(reportId, doctorEmail);
            if (deleted) {
                return ResponseEntity.ok("Report deleted successfully");
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Report not found");
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error deleting report: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to delete report");
        }
    }
}
