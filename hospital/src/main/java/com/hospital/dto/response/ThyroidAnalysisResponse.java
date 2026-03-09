package com.hospital.dto.response;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ThyroidAnalysisResponse {
    private TrendAnalysis tshTrend;
    private TrendAnalysis t3Trend;
    private TrendAnalysis t4Trend;
    private String overallAssessment;
    private String recommendations;
    private List<ChartDataPoint> chartData;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TrendAnalysis {
        private double slope;
        private String trendType; // DECREASING, INCREASING, FLAT, REVERSING
        private String interpretation;
        private double changeRate; // percentage change per day
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ChartDataPoint {
        private String date;
        
        @JsonProperty("TSH")
        private Double TSH;
        
        @JsonProperty("T3")
        private Double T3;
        
        @JsonProperty("T4")
        private Double T4;
        
        @JsonProperty("FreeT3")
        private Double FreeT3;
        
        @JsonProperty("FreeT4")
        private Double FreeT4;
    }
}
