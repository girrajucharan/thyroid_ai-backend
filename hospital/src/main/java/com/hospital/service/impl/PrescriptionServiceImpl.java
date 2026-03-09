package com.hospital.service.impl;

import com.hospital.entity.Prescription;
import com.hospital.repository.PrescriptionRepository;
import com.hospital.service.PrescriptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    private static final Logger logger = LoggerFactory.getLogger(PrescriptionServiceImpl.class);

    private final PrescriptionRepository prescriptionRepository;

    public PrescriptionServiceImpl(PrescriptionRepository prescriptionRepository) {
        this.prescriptionRepository = prescriptionRepository;
    }

    @Override
    public Prescription createPrescription(Prescription prescription) {
        try {
            // Check if a prescription already exists for this appointment
            if (prescription.getAppointmentId() != null) {
                Optional<Prescription> existing = prescriptionRepository
                        .findFirstByAppointmentIdOrderByCreatedAtDesc(prescription.getAppointmentId());

                if (existing.isPresent()) {
                    // Update existing prescription instead of creating a new one
                    logger.info("Prescription already exists for appointment ID: {}. Updating instead of creating new.",
                            prescription.getAppointmentId());
                    return updatePrescription(existing.get().getId(), prescription);
                }
            }

            // Create new prescription
            prescription.setCreatedAt(LocalDateTime.now());
            prescription.setUpdatedAt(LocalDateTime.now());
            Prescription saved = prescriptionRepository.save(prescription);
            logger.info("Prescription created successfully with ID: {}", saved.getId());
            return saved;
        } catch (Exception e) {
            logger.error("Error creating prescription: ", e);
            throw new RuntimeException("Failed to create prescription: " + e.getMessage());
        }
    }

    @Override
    public Prescription updatePrescription(String id, Prescription prescription) {
        try {
            Prescription existing = prescriptionRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Prescription not found with ID: " + id));

            prescription.setId(existing.getId());
            prescription.setCreatedAt(existing.getCreatedAt());
            prescription.setUpdatedAt(LocalDateTime.now());

            Prescription updated = prescriptionRepository.save(prescription);
            logger.info("Prescription updated successfully with ID: {}", id);
            return updated;
        } catch (Exception e) {
            logger.error("Error updating prescription: ", e);
            throw new RuntimeException("Failed to update prescription: " + e.getMessage());
        }
    }

    @Override
    public Prescription getPrescriptionById(String id) {
        try {
            return prescriptionRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Prescription not found with ID: " + id));
        } catch (Exception e) {
            logger.error("Error fetching prescription: ", e);
            throw new RuntimeException("Failed to fetch prescription: " + e.getMessage());
        }
    }

    @Override
    public List<Prescription> getPatientPrescriptions(String patientEmail) {
        try {
            return prescriptionRepository.findByPatientEmailOrderByCreatedAtDesc(patientEmail);
        } catch (Exception e) {
            logger.error("Error fetching patient prescriptions: ", e);
            throw new RuntimeException("Failed to fetch patient prescriptions: " + e.getMessage());
        }
    }

    @Override
    public List<Prescription> getDoctorPrescriptions(String doctorEmail) {
        try {
            return prescriptionRepository.findByDoctorEmail(doctorEmail);
        } catch (Exception e) {
            logger.error("Error fetching doctor prescriptions: ", e);
            throw new RuntimeException("Failed to fetch doctor prescriptions: " + e.getMessage());
        }
    }

    @Override
    public Prescription getPrescriptionByAppointmentId(String appointmentId) {
        try {
            // Get the most recent prescription for this appointment (in case of duplicates)
            Optional<Prescription> prescription = prescriptionRepository
                    .findFirstByAppointmentIdOrderByCreatedAtDesc(appointmentId);

            if (prescription.isPresent()) {
                logger.info("Found prescription for appointment ID: {}", appointmentId);
                return prescription.get();
            } else {
                logger.info("No prescription found for appointment ID: {}", appointmentId);
                return null;
            }
        } catch (Exception e) {
            logger.error("Error fetching prescription by appointment ID: ", e);
            throw new RuntimeException("Failed to fetch prescription: " + e.getMessage());
        }
    }

    @Override
    public void deletePrescription(String id) {
        try {
            prescriptionRepository.deleteById(id);
            logger.info("Prescription deleted successfully with ID: {}", id);
        } catch (Exception e) {
            logger.error("Error deleting prescription: ", e);
            throw new RuntimeException("Failed to delete prescription: " + e.getMessage());
        }
    }
}
