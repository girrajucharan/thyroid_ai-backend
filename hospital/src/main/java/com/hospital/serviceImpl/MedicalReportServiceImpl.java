package com.hospital.serviceImpl;

import com.hospital.dto.response.MedicalReportResponse;
import com.hospital.entity.Doctor;
import com.hospital.entity.MedicalReport;
import com.hospital.entity.Patient;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.MedicalReportRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.service.MedicalReportService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class MedicalReportServiceImpl implements MedicalReportService {

    @Autowired
    private MedicalReportRepository reportRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    private static final String UPLOAD_DIR = "uploads/medical-reports/";

    @Override
    public MedicalReportResponse uploadReport(
            String patientEmail,
            String reportName,
            String reportType,
            String description,
            LocalDateTime reportDate,
            String notes,
            MultipartFile file,
            String doctorEmail
    ) {
        // Fetch patient details
        Optional<Patient> patientOpt = patientRepository.findByEmail(patientEmail);
        if (patientOpt.isEmpty()) {
            throw new IllegalArgumentException("Patient not found with email: " + patientEmail);
        }
        Patient patient = patientOpt.get();

        // Fetch doctor details
        Optional<Doctor> doctorOpt = doctorRepository.findByEmail(doctorEmail);
        if (doctorOpt.isEmpty()) {
            throw new IllegalArgumentException("Doctor not found");
        }
        Doctor doctor = doctorOpt.get();

        // Create upload directory if it doesn't exist
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // Generate unique file name
        String originalFilename = file.getOriginalFilename();
        String fileExtension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                : "";
        String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
        String filePath = UPLOAD_DIR + uniqueFileName;

        try {
            // Save file to disk
            Path path = Paths.get(filePath);
            Files.write(path, file.getBytes());

            // Create medical report entity
            MedicalReport report = new MedicalReport();
            report.setPatientId(patient.getPatientId());
            report.setPatientName(patient.getFirstName() + " " + patient.getLastName());
            report.setPatientEmail(patient.getEmail());
            report.setDoctorId(doctor.getId());
            report.setDoctorName("Dr. " + doctor.getFirstName() + " " + doctor.getLastName());
            report.setDoctorEmail(doctor.getEmail());
            report.setReportName(reportName);
            report.setReportType(reportType);
            report.setDescription(description);
            report.setFileName(originalFilename);
            report.setFilePath(filePath);
            report.setFileType(file.getContentType());
            report.setFileSize(file.getSize());
            report.setUploadedDate(LocalDateTime.now());
            report.setReportDate(reportDate != null ? reportDate : LocalDateTime.now());
            report.setStatus("UPLOADED");
            report.setNotes(notes);

            // Save to database
            MedicalReport savedReport = reportRepository.save(report);

            // Convert to response
            return convertToResponse(savedReport);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file: " + e.getMessage());
        }
    }

    @Override
    public List<MedicalReportResponse> getPatientReports(String patientEmail) {
        List<MedicalReport> reports = reportRepository.findByPatientEmailOrderByUploadedDateDesc(patientEmail);
        return reports.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MedicalReportResponse> getDoctorUploadedReports(String doctorEmail) {
        List<MedicalReport> reports = reportRepository.findByDoctorEmail(doctorEmail);
        return reports.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public MedicalReportResponse getReportById(String reportId) {
        Optional<MedicalReport> reportOpt = reportRepository.findById(reportId);
        if (reportOpt.isEmpty()) {
            throw new IllegalArgumentException("Report not found");
        }
        return convertToResponse(reportOpt.get());
    }

    @Override
    public byte[] downloadReport(String reportId) {
        Optional<MedicalReport> reportOpt = reportRepository.findById(reportId);
        if (reportOpt.isEmpty()) {
            throw new IllegalArgumentException("Report not found");
        }

        MedicalReport report = reportOpt.get();
        try {
            Path path = Paths.get(report.getFilePath());
            
            // Update status to DOWNLOADED
            report.setStatus("DOWNLOADED");
            reportRepository.save(report);
            
            return Files.readAllBytes(path);
        } catch (IOException e) {
            throw new RuntimeException("Failed to download file: " + e.getMessage());
        }
    }

    @Override
    public boolean deleteReport(String reportId, String doctorEmail) {
        Optional<MedicalReport> reportOpt = reportRepository.findById(reportId);
        if (reportOpt.isEmpty()) {
            return false;
        }

        MedicalReport report = reportOpt.get();
        
        // Only the doctor who uploaded can delete
        if (!report.getDoctorEmail().equals(doctorEmail)) {
            throw new IllegalArgumentException("You are not authorized to delete this report");
        }

        try {
            // Delete file from disk
            Path path = Paths.get(report.getFilePath());
            Files.deleteIfExists(path);

            // Delete from database
            reportRepository.deleteById(reportId);
            return true;
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete file: " + e.getMessage());
        }
    }

    private MedicalReportResponse convertToResponse(MedicalReport report) {
        MedicalReportResponse response = new MedicalReportResponse();
        BeanUtils.copyProperties(report, response);
        return response;
    }
}
