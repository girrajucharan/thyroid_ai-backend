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

@Document(collection = "prescriptions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Prescription {

    @Id
    private String id;

    @Field("appointment_id")
    private String appointmentId;

    @Field("patient_email")
    private String patientEmail;

    @Field("patient_name")
    private String patientName;

    @Field("doctor_email")
    private String doctorEmail;

    @Field("doctor_name")
    private String doctorName;

    @Field("medicines")
    private List<Medicine> medicines;

    @Field("diagnosis")
    private String diagnosis;

    @Field("consultation_notes")
    private String consultationNotes;

    @Field("advice")
    private String advice;

    @Field("follow_up_date")
    private String followUpDate;

    @Field("created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Field("updated_at")
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Medicine {
        private String name;
        private String dosage;
        private String frequency;
        private String duration;
        private String instructions;
    }
}
