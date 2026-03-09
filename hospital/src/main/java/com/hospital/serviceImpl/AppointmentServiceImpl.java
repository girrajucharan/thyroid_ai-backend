package com.hospital.serviceImpl;

import com.hospital.dto.request.AppointmentRequest;
import com.hospital.dto.response.AppointmentResponse;
import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentServiceImpl.class);

    @Value("${file.upload-dir:uploads/appointments}")
    private String uploadDir;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Override
    public AppointmentResponse bookAppointment(AppointmentRequest request, String patientEmail,
            MultipartFile[] attachments) {
        // Get patient details
        Optional<Patient> patientOpt = patientRepository.findByEmail(patientEmail);
        if (!patientOpt.isPresent()) {
            throw new IllegalArgumentException("Patient not found");
        }
        Patient patient = patientOpt.get();

        // Get doctor details
        Optional<Doctor> doctorOpt = doctorRepository.findById(request.getDoctorId());
        if (!doctorOpt.isPresent()) {
            throw new IllegalArgumentException("Doctor not found");
        }
        Doctor doctor = doctorOpt.get();

        // Handle file uploads
        List<String> attachmentPaths = new ArrayList<>();
        if (attachments != null && attachments.length > 0) {
            try {
                // Create upload directory if it doesn't exist
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                for (MultipartFile file : attachments) {
                    if (!file.isEmpty()) {
                        // Generate unique filename
                        String originalFilename = file.getOriginalFilename();
                        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                        String filename = UUID.randomUUID().toString() + extension;
                        Path filePath = uploadPath.resolve(filename);

                        // Save file
                        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                        // Store relative path
                        attachmentPaths.add(uploadDir + "/" + filename);

                        logger.info("Saved attachment: {}", filename);
                    }
                }
            } catch (IOException e) {
                logger.error("Error saving attachments", e);
                throw new RuntimeException("Failed to save attachments: " + e.getMessage());
            }
        }

        // Create appointment
        Appointment appointment = Appointment.builder()
                .patientId(patient.getPatientId())
                .patientEmail(patient.getEmail())
                .patientName(patient.getFirstName() + " " + patient.getLastName())
                .doctorId(doctor.getId())
                .doctorName("Dr. " + doctor.getFirstName() + " " + doctor.getLastName())
                .appointmentDate(request.getAppointmentDate())
                .timeSlot(request.getTimeSlot())
                .reason(request.getReason())
                .status("Scheduled")
                .attachments(attachmentPaths.isEmpty() ? null : attachmentPaths)
                .createdAt(LocalDateTime.now())
                .build();

        Appointment savedAppointment = appointmentRepository.save(appointment);
        logger.info("Appointment booked successfully with {} attachments", attachmentPaths.size());
        return mapToResponse(savedAppointment);
    }

    @Override
    public List<AppointmentResponse> getMyAppointments(String patientEmail) {
        List<Appointment> appointments = appointmentRepository.findByPatientEmail(patientEmail);
        return appointments.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AppointmentResponse> getAllAppointments() {
        List<Appointment> appointments = appointmentRepository.findAll();
        return appointments.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AppointmentResponse getAppointmentById(String id) {
        Optional<Appointment> appointment = appointmentRepository.findById(id);
        return appointment.map(this::mapToResponse).orElse(null);
    }

    @Override
    public AppointmentResponse cancelAppointment(String id, String patientEmail) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        if (!appointmentOpt.isPresent()) {
            throw new IllegalArgumentException("Appointment not found");
        }

        Appointment appointment = appointmentOpt.get();

        // Verify that the appointment belongs to the patient
        if (!appointment.getPatientEmail().equals(patientEmail)) {
            throw new IllegalArgumentException("You are not authorized to cancel this appointment");
        }

        appointment.setStatus("Cancelled");
        appointment.setUpdatedAt(LocalDateTime.now());
        Appointment updatedAppointment = appointmentRepository.save(appointment);

        return mapToResponse(updatedAppointment);
    }

    @Override
    public List<AppointmentResponse> getDoctorAppointments(String doctorEmail) {
        // Get doctor by email first
        Optional<Doctor> doctorOpt = doctorRepository.findByEmail(doctorEmail);
        if (!doctorOpt.isPresent()) {
            throw new IllegalArgumentException("Doctor not found");
        }

        List<Appointment> appointments = appointmentRepository.findByDoctorId(doctorOpt.get().getId());
        return appointments.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AppointmentResponse updateAppointmentStatus(String id, String status, String doctorEmail) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        if (!appointmentOpt.isPresent()) {
            throw new IllegalArgumentException("Appointment not found");
        }

        Appointment appointment = appointmentOpt.get();

        // Verify doctor owns this appointment
        Optional<Doctor> doctorOpt = doctorRepository.findByEmail(doctorEmail);
        if (!doctorOpt.isPresent() || !appointment.getDoctorId().equals(doctorOpt.get().getId())) {
            throw new IllegalArgumentException("You are not authorized to update this appointment");
        }

        appointment.setStatus(status);
        appointment.setUpdatedAt(LocalDateTime.now());
        Appointment updatedAppointment = appointmentRepository.save(appointment);

        return mapToResponse(updatedAppointment);
    }

    @Override
    public AppointmentResponse addConsultationNotes(String id, String consultationNotes, String doctorAdvice,
            String doctorEmail) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        if (!appointmentOpt.isPresent()) {
            throw new IllegalArgumentException("Appointment not found");
        }

        Appointment appointment = appointmentOpt.get();

        // Verify doctor owns this appointment
        Optional<Doctor> doctorOpt = doctorRepository.findByEmail(doctorEmail);
        if (!doctorOpt.isPresent() || !appointment.getDoctorId().equals(doctorOpt.get().getId())) {
            throw new IllegalArgumentException("You are not authorized to update this appointment");
        }

        appointment.setConsultationNotes(consultationNotes);
        appointment.setDoctorAdvice(doctorAdvice);
        appointment.setUpdatedAt(LocalDateTime.now());
        Appointment updatedAppointment = appointmentRepository.save(appointment);

        return mapToResponse(updatedAppointment);
    }

    @Override
    public AppointmentResponse completeAppointment(String id, String consultationNotes, String doctorAdvice,
            String doctorEmail) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        if (!appointmentOpt.isPresent()) {
            throw new IllegalArgumentException("Appointment not found");
        }

        Appointment appointment = appointmentOpt.get();

        // Verify doctor owns this appointment
        Optional<Doctor> doctorOpt = doctorRepository.findByEmail(doctorEmail);
        if (!doctorOpt.isPresent() || !appointment.getDoctorId().equals(doctorOpt.get().getId())) {
            throw new IllegalArgumentException("You are not authorized to complete this appointment");
        }

        appointment.setConsultationNotes(consultationNotes);
        appointment.setDoctorAdvice(doctorAdvice);
        appointment.setStatus("Completed");
        appointment.setCompletedAt(LocalDateTime.now());
        appointment.setUpdatedAt(LocalDateTime.now());
        Appointment updatedAppointment = appointmentRepository.save(appointment);

        return mapToResponse(updatedAppointment);
    }

    private AppointmentResponse mapToResponse(Appointment appointment) {
        return AppointmentResponse.builder()
                .id(appointment.getId())
                .patientId(appointment.getPatientId())
                .patientEmail(appointment.getPatientEmail())
                .patientName(appointment.getPatientName())
                .doctorId(appointment.getDoctorId())
                .doctorName(appointment.getDoctorName())
                .appointmentDate(appointment.getAppointmentDate())
                .timeSlot(appointment.getTimeSlot())
                .reason(appointment.getReason())
                .status(appointment.getStatus())
                .attachments(appointment.getAttachments())
                .consultationNotes(appointment.getConsultationNotes())
                .doctorAdvice(appointment.getDoctorAdvice())
                .createdAt(appointment.getCreatedAt())
                .updatedAt(appointment.getUpdatedAt())
                .build();
    }

    @Override
    public ResponseEntity<?> downloadAttachment(String appointmentId, String filename, String userEmail) {
        // Get appointment
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
        if (!appointmentOpt.isPresent()) {
            throw new IllegalArgumentException("Appointment not found");
        }

        Appointment appointment = appointmentOpt.get();

        // Verify user is either the patient or the doctor for this appointment
        Optional<Doctor> doctorOpt = doctorRepository.findByEmail(userEmail);
        boolean isDoctor = doctorOpt.isPresent() && appointment.getDoctorId().equals(doctorOpt.get().getId());
        boolean isPatient = appointment.getPatientEmail().equals(userEmail);

        if (!isDoctor && !isPatient) {
            throw new IllegalArgumentException("You are not authorized to download this file");
        }

        try {
            // Construct file path
            Path filePath = Paths.get(uploadDir).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                logger.error("File not found: {} at path: {}", filename, filePath.toAbsolutePath());
                throw new IllegalArgumentException("File not found or not readable: " + filename);
            }

            // Determine content type
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            logger.info("Serving attachment: {} (type: {}) for user: {}", filename, contentType, userEmail);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (MalformedURLException e) {
            logger.error("Malformed URL for file: {}", filename, e);
            throw new IllegalArgumentException("Invalid file path");
        } catch (IOException e) {
            logger.error("Error reading file: {}", filename, e);
            throw new RuntimeException("Error reading file: " + e.getMessage());
        }
    }
}
