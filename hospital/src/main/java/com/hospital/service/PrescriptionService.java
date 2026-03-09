package com.hospital.service;

import com.hospital.entity.Prescription;
import java.util.List;

public interface PrescriptionService {

    Prescription createPrescription(Prescription prescription);

    Prescription updatePrescription(String id, Prescription prescription);

    Prescription getPrescriptionById(String id);

    List<Prescription> getPatientPrescriptions(String patientEmail);

    List<Prescription> getDoctorPrescriptions(String doctorEmail);

    Prescription getPrescriptionByAppointmentId(String appointmentId);

    void deletePrescription(String id);
}
