package com.hospital.repository;

import com.hospital.entity.MedicalReport;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicalReportRepository extends MongoRepository<MedicalReport, String> {
    List<MedicalReport> findByPatientId(String patientId);
    List<MedicalReport> findByPatientEmail(String patientEmail);
    List<MedicalReport> findByDoctorId(String doctorId);
    List<MedicalReport> findByDoctorEmail(String doctorEmail);
    List<MedicalReport> findByPatientIdOrderByUploadedDateDesc(String patientId);
    List<MedicalReport> findByPatientEmailOrderByUploadedDateDesc(String patientEmail);
}
