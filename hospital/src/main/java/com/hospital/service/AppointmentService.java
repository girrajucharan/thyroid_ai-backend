package com.hospital.service;

import com.hospital.dto.request.AppointmentRequest;
import com.hospital.dto.response.AppointmentResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AppointmentService {

    AppointmentResponse bookAppointment(AppointmentRequest request, String patientEmail, MultipartFile[] attachments);

    List<AppointmentResponse> getMyAppointments(String patientEmail);

    List<AppointmentResponse> getAllAppointments();

    AppointmentResponse getAppointmentById(String id);

    AppointmentResponse cancelAppointment(String id, String patientEmail);

    List<AppointmentResponse> getDoctorAppointments(String doctorEmail);

    AppointmentResponse updateAppointmentStatus(String id, String status, String doctorEmail);

    AppointmentResponse addConsultationNotes(String id, String consultationNotes, String doctorAdvice,
            String doctorEmail);

    AppointmentResponse completeAppointment(String id, String consultationNotes, String doctorAdvice,
            String doctorEmail);

    ResponseEntity<?> downloadAttachment(String appointmentId, String filename, String userEmail);
}
