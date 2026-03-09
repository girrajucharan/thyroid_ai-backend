package com.hospital.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientMedicalHistoryResponse {
    
    // Patient Details
    private String patientId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String gender;
    private String dateOfBirth;
    private String address;
    private String city;
    private String state;
    private String country;
    private String registrationDate;
    
    // Medical History Data
    private List<AppointmentResponse> appointments;
    private List<MedicalReportResponse> medicalReports;
    
    // Statistics
    private int totalAppointments;
    private int completedAppointments;
    private int scheduledAppointments;
    private int cancelledAppointments;
    private int totalReports;
}
