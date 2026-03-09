package com.hospital.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentResponse {

    private String id;
    private String patientId;
    private String patientEmail;
    private String patientName;
    private String doctorId;
    private String doctorName;
    private String appointmentDate;
    private String timeSlot;
    private String reason;
    private String status;
    private List<String> attachments; // File paths of uploaded documents
    private String consultationNotes;
    private String doctorAdvice;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
