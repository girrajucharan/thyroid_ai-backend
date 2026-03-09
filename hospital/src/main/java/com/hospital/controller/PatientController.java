package com.hospital.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hospital.dto.request.PatientRegistrationRequest;
import com.hospital.dto.response.AppointmentResponse;
import com.hospital.dto.response.MedicalReportResponse;
import com.hospital.dto.response.PatientMedicalHistoryResponse;
import com.hospital.dto.response.PatientResponse;
import com.hospital.entity.Patient;
import com.hospital.exception.EmailAlreadyExistsException;
import com.hospital.repository.PatientRepository;
import com.hospital.security.SecurityUtil;
import com.hospital.service.AppointmentService;
import com.hospital.service.MedicalReportService;
import com.hospital.service.PatientService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

	private static final Logger logger = LoggerFactory.getLogger(PatientController.class);

	private final PatientService patientService;
	private final SecurityUtil securityUtil;
	private final AppointmentService appointmentService;
	private final MedicalReportService medicalReportService;
	private final PatientRepository patientRepository;

	public PatientController(PatientService patientService, SecurityUtil securityUtil,
			AppointmentService appointmentService, MedicalReportService medicalReportService,
			PatientRepository patientRepository) {
		this.patientService = patientService;
		this.securityUtil = securityUtil;
		this.appointmentService = appointmentService;
		this.medicalReportService = medicalReportService;
		this.patientRepository = patientRepository;
	}

	// Public endpoint - No authentication required
	@PostMapping("/register")
	public ResponseEntity<?> registerPatient(@Valid @RequestBody PatientRegistrationRequest request) {
		try {
			PatientResponse response = patientService.registerPatient(request);
			return ResponseEntity.ok(response);
		} catch (EmailAlreadyExistsException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email is already registered.");
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An unexpected error occurred: " + e.getMessage());
		}
	}

	// Admin only endpoint
	@GetMapping("/fetchAllPatients")
	public ResponseEntity<?> getAllPatientDetails() {
		try {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

			if (!securityUtil.isAdmin(authentication)) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN)
						.body("Access denied. Only administrators can access this resource.");
			}

			List<PatientResponse> patientResponse = patientService.getAllPatients();
			return ResponseEntity.ok(patientResponse);
		} catch (Exception e) {
			logger.error("Error fetching all patients: ", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while fetching patient details: " + e.getMessage());
		}
	}

	// Endpoint accessible by both Admin and Patient (with proper authorization)
	@GetMapping("/details/{email}")
	public ResponseEntity<?> getPatientDetails(@PathVariable String email) {
		try {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			UserDetails userDetails = (UserDetails) authentication.getPrincipal();

			// Allow access if user is admin or if user is requesting their own details
			if (!securityUtil.isAdmin(authentication) && !userDetails.getUsername().equals(email)) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN)
						.body("Access denied. You can only view your own details.");
			}

			PatientResponse patient = patientService.getPatientByEmail(email);
			if (patient == null) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Patient not found with email: " + email);
			}

			return ResponseEntity.ok(patient);
		} catch (Exception e) {
			logger.error("Error fetching patient details: ", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while fetching patient details");
		}
	}

	// Endpoint for patients to view their own details
	@GetMapping("/mydetails")
	public ResponseEntity<?> getMyDetails() {
		try {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			String email = ((UserDetails) authentication.getPrincipal()).getUsername();

			PatientResponse patient = patientService.getPatientByEmail(email);
			if (patient == null) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Patient details not found");
			}

			return ResponseEntity.ok(patient);
		} catch (Exception e) {
			logger.error("Error fetching patient details: ", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while fetching your details");
		}
	}

	// Endpoint for updating patient details (accessible by both Admin and Patient
	// with proper authorization)
	@PutMapping("/update/{email}")
	public ResponseEntity<?> updatePatient(@PathVariable String email,
			@Valid @RequestBody PatientResponse updatedPatient) {
		try {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			UserDetails userDetails = (UserDetails) authentication.getPrincipal();

			// Allow update if user is admin or if user is updating their own details
			if (!securityUtil.isAdmin(authentication) && !userDetails.getUsername().equals(email)) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN)
						.body("Access denied. You can only update your own details.");
			}

			PatientResponse updated = patientService.updatePatient(email, updatedPatient);
			return ResponseEntity.ok(updated);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid data provided: " + e.getMessage());
		} catch (Exception e) {
			logger.error("Error updating patient: ", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while updating patient details");
		}
	}

	@DeleteMapping("/delete/{email}")
	public ResponseEntity<?> deletePatient(@PathVariable String email) {
		try {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			UserDetails userDetails = (UserDetails) authentication.getPrincipal();

			// Allow delete if user is admin or if user is deleting their own details
			if (!securityUtil.isAdmin(authentication) && !userDetails.getUsername().equals(email)) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN)
						.body("Access denied. You can only delete your own details.");
			}

			boolean deleted = patientService.deletePatient(email);

			if (deleted) {
				return ResponseEntity.ok("Patient deleted successfully.");
			} else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Patient not found with the provided email.");
			}
		} catch (Exception e) {
			logger.error("Error deleting patient: ", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while deleting patient details.");
		}
	}

	// Get comprehensive medical history for a patient (for doctors)
	@GetMapping("/medical-history/{email}")
	public ResponseEntity<?> getPatientMedicalHistory(@PathVariable String email) {
		try {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			
			// Allow access if user is admin, doctor, or the patient themselves
			if (!securityUtil.isAdmin(authentication) && !securityUtil.isDoctor(authentication)) {
				UserDetails userDetails = (UserDetails) authentication.getPrincipal();
				if (!userDetails.getUsername().equals(email)) {
					return ResponseEntity.status(HttpStatus.FORBIDDEN)
							.body("Access denied. You can only view your own medical history.");
				}
			}

			// Get patient details
			PatientResponse patient = patientService.getPatientByEmail(email);
			if (patient == null) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body("Patient not found with email: " + email);
			}

			// Get patient entity for additional fields
			Patient patientEntity = patientRepository.findByEmail(email).orElse(null);
			if (patientEntity == null) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body("Patient entity not found with email: " + email);
			}

			// Get appointments
			List<AppointmentResponse> appointments = appointmentService.getMyAppointments(email);
			
			// Get medical reports
			List<MedicalReportResponse> reports = medicalReportService.getPatientReports(email);
			
			// Calculate statistics
			int totalAppointments = appointments.size();
			int completedAppointments = (int) appointments.stream()
					.filter(a -> "COMPLETED".equalsIgnoreCase(a.getStatus()))
					.count();
			int scheduledAppointments = (int) appointments.stream()
					.filter(a -> "SCHEDULED".equalsIgnoreCase(a.getStatus()) || 
							     "CONFIRMED".equalsIgnoreCase(a.getStatus()))
					.count();
			int cancelledAppointments = (int) appointments.stream()
					.filter(a -> "CANCELLED".equalsIgnoreCase(a.getStatus()))
					.count();
			int totalReports = reports.size();
			
			// Build response
			PatientMedicalHistoryResponse response = PatientMedicalHistoryResponse.builder()
					.patientId(patient.getPatientId())
					.firstName(patient.getFirstName())
					.lastName(patient.getLastName())
					.email(patient.getEmail())
					.phoneNumber(patient.getPhoneNumber())
					.gender(patient.getGender())
					.dateOfBirth(patient.getDateOfBirth())
					.address(patientEntity.getAddress())
					.city(patient.getCity())
					.state(patient.getState())
					.country(patient.getCountry())
					.registrationDate(patientEntity.getRegistrationDate() != null ? 
							patientEntity.getRegistrationDate().toString() : "N/A")
					.appointments(appointments)
					.medicalReports(reports)
					.totalAppointments(totalAppointments)
					.completedAppointments(completedAppointments)
					.scheduledAppointments(scheduledAppointments)
					.cancelledAppointments(cancelledAppointments)
					.totalReports(totalReports)
					.build();
			
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			logger.error("Error fetching patient medical history: ", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while fetching patient medical history: " + e.getMessage());
		}
	}

}