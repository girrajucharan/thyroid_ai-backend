package com.hospital.repository;

import com.hospital.entity.Prescription;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrescriptionRepository extends MongoRepository<Prescription, String> {

    List<Prescription> findByPatientEmail(String patientEmail);

    List<Prescription> findByDoctorEmail(String doctorEmail);

    // Changed to return List to handle multiple prescriptions for same appointment
    List<Prescription> findByAppointmentId(String appointmentId);

    // Get the most recent prescription for an appointment
    Optional<Prescription> findFirstByAppointmentIdOrderByCreatedAtDesc(String appointmentId);

    List<Prescription> findByPatientEmailOrderByCreatedAtDesc(String patientEmail);
}
