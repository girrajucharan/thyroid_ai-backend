package com.hospital.dto.request;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class ThyroidDataRequest {
    private List<ThyroidReading> readings;
    
    @Data
    public static class ThyroidReading {
        private LocalDate date;
        private Double tsh;
        private Double t3;
        private Double t4;
    }
}
