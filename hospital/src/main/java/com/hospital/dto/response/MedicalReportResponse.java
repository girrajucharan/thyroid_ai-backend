package com.hospital.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MedicalReportResponse {
    private String id;
    private String patientId;
    private String patientName;
    private String patientEmail;
    private String doctorId;
    private String doctorName;
    private String doctorEmail;
    private String reportName;
    private String reportType;
    private String description;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private LocalDateTime uploadedDate;
    private LocalDateTime reportDate;
    private String status;
    private String notes;
}
