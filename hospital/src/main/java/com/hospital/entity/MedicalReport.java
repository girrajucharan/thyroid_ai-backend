package com.hospital.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Document(collection = "medical_reports")
public class MedicalReport {
    @Id
    private String id;
    
    private String patientId;
    private String patientName;
    private String patientEmail;
    
    private String doctorId;
    private String doctorName;
    private String doctorEmail;
    
    private String reportName;
    private String reportType; // Lab Test, X-Ray, MRI, CT Scan, Prescription, etc.
    private String description;
    private String fileName;
    private String filePath;
    private String fileType; // PDF, JPG, PNG, etc.
    private Long fileSize; // in bytes
    
    private LocalDateTime uploadedDate;
    private LocalDateTime reportDate; // Date of the test/examination
    
    private String status; // UPLOADED, VIEWED, DOWNLOADED
    private String notes; // Additional notes from doctor
}
