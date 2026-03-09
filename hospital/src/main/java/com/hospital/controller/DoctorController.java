package com.hospital.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.hospital.dto.request.DoctorRequest;
import com.hospital.dto.response.AppointmentResponse;
import com.hospital.dto.response.DoctorDashboardStats;
import com.hospital.dto.response.DoctorResponse;
import com.hospital.exception.EmailAlreadyExistsException;
import com.hospital.security.SecurityUtil;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

	private static final Logger logger = LoggerFactory.getLogger(DoctorController.class);

	@Autowired
	private DoctorService doctorService;

	@Autowired
	private SecurityUtil securityUtil;

	@Autowired
	private AppointmentService appointmentService;

	@PostMapping("/registerDoctor")
	public ResponseEntity<?> registerDoctor(@Valid @RequestBody DoctorRequest request) {
		try {
			DoctorResponse response = doctorService.registerDoctor(request);
			return ResponseEntity.ok(response);
		} catch (EmailAlreadyExistsException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email is already registered.");
		} catch (Exception e) {
			logger.error("Error registering doctor: ", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An unexpected error occurred: " + e.getMessage());
		}
	}

	// Public endpoint - Accessible by all authenticated users (for booking
	// appointments)
	@GetMapping("/list")
	public ResponseEntity<?> getDoctorsList() {
		try {
			List<DoctorResponse> doctorResponses = doctorService.fetchAllDoctors();
			return ResponseEntity.ok(doctorResponses);
		} catch (Exception e) {
			logger.error("Error fetching doctors list: ", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while fetching doctor list: " + e.getMessage());
		}
	}

	// Admin only endpoint
	@GetMapping("/fetchAllDoctors")
	public ResponseEntity<?> getAllDoctors() {
		try {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

			if (!securityUtil.isAdmin(authentication)) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN)
						.body("Access denied. Only administrators can access this resource.");
			}

			List<DoctorResponse> doctorResponses = doctorService.fetchAllDoctors();
			return ResponseEntity.ok(doctorResponses);
		} catch (Exception e) {
			logger.error("Error fetching all doctors: ", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while fetching doctor details: " + e.getMessage());
		}
	}

	@GetMapping("/details/{email}")
	public ResponseEntity<?> getDoctorDetails(@PathVariable String email) {
		try {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			UserDetails userDetails = (UserDetails) authentication.getPrincipal();

			if (!securityUtil.isAdmin(authentication) && !userDetails.getUsername().equals(email)) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN)
						.body("Access denied. You can only view your own details.");
			}

			DoctorResponse doctor = doctorService.fetchDoctorByEmail(email);
			if (doctor == null) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Doctor not found with email: " + email);
			}

			return ResponseEntity.ok(doctor);
		} catch (Exception e) {
			logger.error("Error fetching doctor details: ", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while fetching doctor details");
		}
	}

	@GetMapping("/mydetails")
	public ResponseEntity<?> getMyDetails() {
		try {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			String email = ((UserDetails) authentication.getPrincipal()).getUsername();

			DoctorResponse doctor = doctorService.fetchDoctorByEmail(email);
			if (doctor == null) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Doctor details not found");
			}

			return ResponseEntity.ok(doctor);
		} catch (Exception e) {
			logger.error("Error fetching doctor details: ", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while fetching your details");
		}
	}

	@PutMapping("/update/{email}")
	public ResponseEntity<?> updateDoctor(@PathVariable String email,
			@Valid @RequestBody DoctorResponse updatedDoctor) {
		try {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			UserDetails userDetails = (UserDetails) authentication.getPrincipal();

			if (!securityUtil.isAdmin(authentication) && !userDetails.getUsername().equals(email)) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN)
						.body("Access denied. You can only update your own details.");
			}

			DoctorResponse updated = doctorService.updateDoctor(email, updatedDoctor);
			return ResponseEntity.ok(updated);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid data provided: " + e.getMessage());
		} catch (Exception e) {
			logger.error("Error updating doctor: ", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while updating doctor details");
		}
	}

	@DeleteMapping("/delete/{email}")
	public ResponseEntity<?> deleteDoctor(@PathVariable String email) {
		try {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			UserDetails userDetails = (UserDetails) authentication.getPrincipal();

			if (!securityUtil.isAdmin(authentication) && !userDetails.getUsername().equals(email)) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN)
						.body("Access denied. You can only delete your own details.");
			}

			boolean deleted = doctorService.deleteDoctor(email);

			if (deleted) {
				return ResponseEntity.ok("Doctor deleted successfully.");
			} else {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Doctor not found with the provided email.");
			}
		} catch (Exception e) {
			logger.error("Error deleting doctor: ", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while deleting doctor details.");
		}
	}

	// Get doctor dashboard statistics
	@GetMapping("/dashboard/stats")
	public ResponseEntity<?> getDoctorDashboardStats() {
		try {
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			String doctorEmail = ((UserDetails) authentication.getPrincipal()).getUsername();

			logger.info("Fetching dashboard stats for doctor: {}", doctorEmail);

			// Get all appointments for the doctor
			List<AppointmentResponse> allAppointments = appointmentService.getDoctorAppointments(doctorEmail);
			
			// Get today's date
			java.time.LocalDate today = java.time.LocalDate.now();
			String todayStr = today.toString();
			
			// Filter today's appointments
			List<AppointmentResponse> todayAppointmentsList = allAppointments.stream()
					.filter(a -> a.getAppointmentDate() != null && a.getAppointmentDate().equals(todayStr))
					.toList();
			
			// Calculate statistics
			int todayAppointments = todayAppointmentsList.size();
			int completedToday = (int) todayAppointmentsList.stream()
					.filter(a -> "COMPLETED".equalsIgnoreCase(a.getStatus()))
					.count();
			int pendingAppointments = (int) todayAppointmentsList.stream()
					.filter(a -> "SCHEDULED".equalsIgnoreCase(a.getStatus()) || 
							     "CONFIRMED".equalsIgnoreCase(a.getStatus()))
					.count();
			int cancelledAppointments = (int) allAppointments.stream()
					.filter(a -> "CANCELLED".equalsIgnoreCase(a.getStatus()))
					.count();
			
			// Count unique patients
			int totalPatients = (int) allAppointments.stream()
					.map(AppointmentResponse::getPatientEmail)
					.distinct()
					.count();
			
			// Get weekly statistics (last 7 days)
			List<DoctorDashboardStats.WeeklyStats> weeklyStats = new java.util.ArrayList<>();
			for (int i = 6; i >= 0; i--) {
				java.time.LocalDate date = today.minusDays(i);
				String dateStr = date.toString();
				String dayName = date.getDayOfWeek().toString().substring(0, 3);
				
				List<AppointmentResponse> dayAppointments = allAppointments.stream()
						.filter(a -> a.getAppointmentDate() != null && a.getAppointmentDate().equals(dateStr))
						.toList();
				
				int dayCompleted = (int) dayAppointments.stream()
						.filter(a -> "COMPLETED".equalsIgnoreCase(a.getStatus()))
						.count();
				int dayCancelled = (int) dayAppointments.stream()
						.filter(a -> "CANCELLED".equalsIgnoreCase(a.getStatus()))
						.count();
				
				weeklyStats.add(DoctorDashboardStats.WeeklyStats.builder()
						.day(dayName)
						.appointments(dayAppointments.size())
						.completed(dayCompleted)
						.cancelled(dayCancelled)
						.build());
			}
			
			// Get recent patients (last 5 unique patients)
			List<DoctorDashboardStats.RecentPatient> recentPatients = allAppointments.stream()
					.sorted((a1, a2) -> a2.getAppointmentDate().compareTo(a1.getAppointmentDate()))
					.limit(5)
					.map(a -> DoctorDashboardStats.RecentPatient.builder()
							.name(a.getPatientName())
							.email(a.getPatientEmail())
							.lastVisit(a.getAppointmentDate())
							.reason(a.getReason())
							.build())
					.toList();
			
			// Build response
			DoctorDashboardStats stats = DoctorDashboardStats.builder()
					.todayAppointments(todayAppointments)
					.totalPatients(totalPatients)
					.completedToday(completedToday)
					.pendingAppointments(pendingAppointments)
					.cancelledAppointments(cancelledAppointments)
					.totalReports(0) // TODO: Add when report counting is implemented
					.todayAppointmentList(todayAppointmentsList)
					.weeklyAppointments(weeklyStats)
					.recentPatients(recentPatients)
					.build();
			
			return ResponseEntity.ok(stats);
		} catch (Exception e) {
			logger.error("Error fetching doctor dashboard stats: ", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while fetching dashboard statistics: " + e.getMessage());
		}
	}

}
