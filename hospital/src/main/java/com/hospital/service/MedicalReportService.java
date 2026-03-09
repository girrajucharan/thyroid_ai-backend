package com.hospital.service;

import com.hospital.dto.response.MedicalReportResponse;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

public interface MedicalReportService {
    MedicalReportResponse uploadReport(
            String patientEmail,
            String reportName,
            String reportType,
            String description,
            LocalDateTime reportDate,
            String notes,
            MultipartFile file,
            String doctorEmail
    );
    
    List<MedicalReportResponse> getPatientReports(String patientEmail);
    List<MedicalReportResponse> getDoctorUploadedReports(String doctorEmail);
    MedicalReportResponse getReportById(String reportId);
    byte[] downloadReport(String reportId);
    boolean deleteReport(String reportId, String doctorEmail);
}
