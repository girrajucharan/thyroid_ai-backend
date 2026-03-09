package com.hospital.serviceImpl;

import com.hospital.dto.request.ThyroidDataRequest;
import com.hospital.dto.response.ThyroidAnalysisResponse;
import com.hospital.service.ThyroidAnalysisService;
import com.hospital.service.OllamaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class ThyroidAnalysisServiceImpl implements ThyroidAnalysisService {

    private static final Logger logger = LoggerFactory.getLogger(ThyroidAnalysisServiceImpl.class);

    @Autowired
    private OllamaService ollamaService;

    @Override
    public ThyroidAnalysisResponse analyzeThyroidData(ThyroidDataRequest request) {
        List<ThyroidDataRequest.ThyroidReading> readings = request.getReadings();

        if (readings == null || readings.size() < 2) {
            throw new IllegalArgumentException("At least 2 readings are required for trend analysis");
        }

        // Sort readings by date
        readings.sort((a, b) -> a.getDate().compareTo(b.getDate()));

        // Calculate trends
        ThyroidAnalysisResponse.TrendAnalysis tshTrend = calculateTrend(readings, "TSH");
        ThyroidAnalysisResponse.TrendAnalysis t3Trend = calculateTrend(readings, "T3");
        ThyroidAnalysisResponse.TrendAnalysis t4Trend = calculateTrend(readings, "T4");

        // Generate AI-powered overall assessment
        String dataString = formatDataForAI(readings, tshTrend, t3Trend, t4Trend);
        String aiAssessment = ollamaService.analyzeThyroidData(dataString);

        // Extract recommendations from AI response
        String recommendations = extractRecommendations(aiAssessment);

        // Prepare chart data
        List<ThyroidAnalysisResponse.ChartDataPoint> chartData = prepareChartData(readings);

        ThyroidAnalysisResponse response = new ThyroidAnalysisResponse();
        response.setTshTrend(tshTrend);
        response.setT3Trend(t3Trend);
        response.setT4Trend(t4Trend);
        response.setOverallAssessment(aiAssessment);
        response.setRecommendations(recommendations);
        response.setChartData(chartData);

        return response;
    }

    @Override
    public ThyroidAnalysisResponse analyzeFromFile(MultipartFile file) {
        try {
            ThyroidDataRequest request = parseFile(file);
            return analyzeThyroidData(request);
        } catch (Exception e) {
            logger.error("Error parsing file: ", e);
            throw new RuntimeException("Failed to parse thyroid data file: " + e.getMessage());
        }
    }

    private ThyroidAnalysisResponse.TrendAnalysis calculateTrend(
            List<ThyroidDataRequest.ThyroidReading> readings, String type) {

        List<Double> values = new ArrayList<>();
        List<Long> daysSinceStart = new ArrayList<>();

        LocalDate startDate = readings.get(0).getDate();

        for (ThyroidDataRequest.ThyroidReading reading : readings) {
            Double value = null;
            switch (type) {
                case "TSH":
                    value = reading.getTsh();
                    break;
                case "T3":
                    value = reading.getT3();
                    break;
                case "T4":
                    value = reading.getT4();
                    break;
            }

            if (value != null) {
                values.add(value);
                long days = ChronoUnit.DAYS.between(startDate, reading.getDate());
                daysSinceStart.add(days);
            }
        }

        if (values.size() < 2) {
            return new ThyroidAnalysisResponse.TrendAnalysis(
                    0.0, "INSUFFICIENT_DATA", "Not enough data points for analysis", 0.0);
        }

        // Calculate slope using linear regression
        double slope = calculateSlope(daysSinceStart, values);
        double changeRate = calculateChangeRate(values);
        String trendType = determineTrendType(slope, values);
        String interpretation = interpretTrend(type, slope, trendType, values);

        return new ThyroidAnalysisResponse.TrendAnalysis(
                slope, trendType, interpretation, changeRate);
    }

    private double calculateSlope(List<Long> x, List<Double> y) {
        int n = x.size();
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;

        for (int i = 0; i < n; i++) {
            sumX += x.get(i);
            sumY += y.get(i);
            sumXY += x.get(i) * y.get(i);
            sumX2 += x.get(i) * x.get(i);
        }

        double slope = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
        return slope;
    }

    private double calculateChangeRate(List<Double> values) {
        if (values.size() < 2)
            return 0.0;

        double firstValue = values.get(0);
        double lastValue = values.get(values.size() - 1);

        if (firstValue == 0)
            return 0.0;

        return ((lastValue - firstValue) / firstValue) * 100;
    }

    private String determineTrendType(double slope, List<Double> values) {
        double threshold = 0.01; // Threshold for considering flat

        if (Math.abs(slope) < threshold) {
            return "FLAT";
        }

        // Check for reversal (values go down then up, or up then down)
        boolean hasReversal = detectReversal(values);
        if (hasReversal) {
            return "REVERSING";
        }

        if (slope < 0) {
            return "DECREASING";
        } else {
            return "INCREASING";
        }
    }

    private boolean detectReversal(List<Double> values) {
        if (values.size() < 3)
            return false;

        int increasingCount = 0;
        int decreasingCount = 0;

        for (int i = 1; i < values.size(); i++) {
            if (values.get(i) > values.get(i - 1))
                increasingCount++;
            if (values.get(i) < values.get(i - 1))
                decreasingCount++;
        }

        // If both increasing and decreasing trends exist
        return increasingCount > 0 && decreasingCount > 0;
    }

    private String interpretTrend(String type, double slope, String trendType, List<Double> values) {
        double currentValue = values.get(values.size() - 1);

        StringBuilder interpretation = new StringBuilder();

        switch (type) {
            case "TSH":
                interpretation.append("TSH is ").append(trendType.toLowerCase()).append(". ");
                if (trendType.equals("DECREASING")) {
                    interpretation.append("This is typically positive for hypothyroid patients on treatment.");
                } else if (trendType.equals("INCREASING")) {
                    interpretation.append(
                            "Rising TSH may indicate insufficient thyroid hormone replacement or disease progression.");
                } else if (trendType.equals("FLAT")) {
                    interpretation.append("Stable TSH suggests consistent thyroid function.");
                } else if (trendType.equals("REVERSING")) {
                    interpretation.append("Fluctuating TSH requires attention and possible medication adjustment.");
                }
                interpretation.append(" Current value: ").append(String.format("%.2f", currentValue)).append(" mIU/L");
                break;

            case "T3":
                interpretation.append("T3 is ").append(trendType.toLowerCase()).append(". ");
                interpretation.append("Current value: ").append(String.format("%.2f", currentValue)).append(" ng/dL");
                break;

            case "T4":
                interpretation.append("T4 is ").append(trendType.toLowerCase()).append(". ");
                interpretation.append("Current value: ").append(String.format("%.2f", currentValue)).append(" μg/dL");
                break;
        }

        return interpretation.toString();
    }

    private String formatDataForAI(
            List<ThyroidDataRequest.ThyroidReading> readings,
            ThyroidAnalysisResponse.TrendAnalysis tshTrend,
            ThyroidAnalysisResponse.TrendAnalysis t3Trend,
            ThyroidAnalysisResponse.TrendAnalysis t4Trend) {

        StringBuilder sb = new StringBuilder();
        sb.append("THYROID LAB RESULTS OVER TIME:\n\n");

        for (ThyroidDataRequest.ThyroidReading reading : readings) {
            sb.append("Date: ").append(reading.getDate()).append("\n");
            if (reading.getTsh() != null)
                sb.append("  TSH: ").append(reading.getTsh()).append(" mIU/L\n");
            if (reading.getT3() != null)
                sb.append("  T3: ").append(reading.getT3()).append(" ng/dL\n");
            if (reading.getT4() != null)
                sb.append("  T4: ").append(reading.getT4()).append(" μg/dL\n");
            sb.append("\n");
        }

        sb.append("TREND ANALYSIS:\n\n");
        sb.append("TSH Trend: ").append(tshTrend.getTrendType())
                .append(" (Slope: ").append(String.format("%.4f", tshTrend.getSlope()))
                .append(", Change: ").append(String.format("%.2f", tshTrend.getChangeRate())).append("%)\n");

        if (t3Trend.getTrendType() != null && !t3Trend.getTrendType().equals("INSUFFICIENT_DATA")) {
            sb.append("T3 Trend: ").append(t3Trend.getTrendType())
                    .append(" (Slope: ").append(String.format("%.4f", t3Trend.getSlope()))
                    .append(", Change: ").append(String.format("%.2f", t3Trend.getChangeRate())).append("%)\n");
        }

        if (t4Trend.getTrendType() != null && !t4Trend.getTrendType().equals("INSUFFICIENT_DATA")) {
            sb.append("T4 Trend: ").append(t4Trend.getTrendType())
                    .append(" (Slope: ").append(String.format("%.4f", t4Trend.getSlope()))
                    .append(", Change: ").append(String.format("%.2f", t4Trend.getChangeRate())).append("%)\n");
        }

        return sb.toString();
    }

    private String extractRecommendations(String aiAssessment) {
        // Simple extraction - look for recommendation section
        if (aiAssessment.toLowerCase().contains("recommend")) {
            int index = aiAssessment.toLowerCase().indexOf("recommend");
            return aiAssessment.substring(index);
        }
        return "Consult with your healthcare provider for personalized recommendations based on these results.";
    }

    private List<ThyroidAnalysisResponse.ChartDataPoint> prepareChartData(
            List<ThyroidDataRequest.ThyroidReading> readings) {
        List<ThyroidAnalysisResponse.ChartDataPoint> chartData = new ArrayList<>();

        for (ThyroidDataRequest.ThyroidReading reading : readings) {
            ThyroidAnalysisResponse.ChartDataPoint point = new ThyroidAnalysisResponse.ChartDataPoint();
            point.setDate(reading.getDate().toString()); // Format: yyyy-MM-dd
            point.setTSH(reading.getTsh());
            point.setT3(reading.getT3());
            point.setT4(reading.getT4());
            // Generate estimated Free T3 and Free T4 based on total hormones
            // Free T3 typically 2.4-4.0 pg/mL (roughly 3% of T3)
            // Free T4 typically 0.8-1.8 ng/dL (roughly 20% of T4)
            point.setFreeT3(reading.getT3() != null ? reading.getT3() * 0.03 : null);
            point.setFreeT4(reading.getT4() != null ? reading.getT4() * 0.2 : null);
            chartData.add(point);
        }

        return chartData;
    }

    private ThyroidDataRequest parseFile(MultipartFile file) throws Exception {
        ThyroidDataRequest request = new ThyroidDataRequest();
        List<ThyroidDataRequest.ThyroidReading> readings = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            boolean isFirstLine = true;

            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue; // Skip header
                }

                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    ThyroidDataRequest.ThyroidReading reading = new ThyroidDataRequest.ThyroidReading();

                    // Format: Date,TSH,T3,T4
                    reading.setDate(LocalDate.parse(parts[0].trim()));

                    if (parts.length > 1 && !parts[1].trim().isEmpty()) {
                        reading.setTsh(Double.parseDouble(parts[1].trim()));
                    }
                    if (parts.length > 2 && !parts[2].trim().isEmpty()) {
                        reading.setT3(Double.parseDouble(parts[2].trim()));
                    }
                    if (parts.length > 3 && !parts[3].trim().isEmpty()) {
                        reading.setT4(Double.parseDouble(parts[3].trim()));
                    }

                    readings.add(reading);
                }
            }
        }

        request.setReadings(readings);
        return request;
    }
}
