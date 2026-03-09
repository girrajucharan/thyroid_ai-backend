package com.hospital.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "appointments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Appointment {

    @Id
    private String id;

    @Field("patient_id")
    private String patientId;

    @Field("patient_email")
    private String patientEmail;

    @Field("patient_name")
    private String patientName;

    @Field("doctor_id")
    private String doctorId;

    @Field("doctor_name")
    private String doctorName;

    @Field("appointment_date")
    private String appointmentDate;

    @Field("time_slot")
    private String timeSlot;

    private String reason;

    @Field("status")
    @Builder.Default
    private String status = "Scheduled"; // Scheduled, Confirmed, Completed, Cancelled

    @Field("attachments")
    private List<String> attachments; // File paths of uploaded documents

    @Field("consultation_notes")
    private String consultationNotes;

    @Field("doctor_advice")
    private String doctorAdvice;

    @Field("completed_at")
    private LocalDateTime completedAt;

    @Field("created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Field("updated_at")
    private LocalDateTime updatedAt;
}
