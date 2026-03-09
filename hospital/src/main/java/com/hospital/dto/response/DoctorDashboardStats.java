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
public class DoctorDashboardStats {
    
    // Basic Statistics
    private int todayAppointments;
    private int totalPatients;
    private int completedToday;
    private int pendingAppointments;
    private int cancelledAppointments;
    private int totalReports;
    
    // Today's Appointments
    private List<AppointmentResponse> todayAppointmentList;
    
    // Weekly Statistics
    private List<WeeklyStats> weeklyAppointments;
    
    // Recent Patients
    private List<RecentPatient> recentPatients;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WeeklyStats {
        private String day;
        private int appointments;
        private int completed;
        private int cancelled;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentPatient {
        private String name;
        private String email;
        private String lastVisit;
        private String reason;
    }
}
