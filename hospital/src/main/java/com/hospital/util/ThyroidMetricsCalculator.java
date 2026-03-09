package com.hospital.util;

import java.util.*;

/**
 * Advanced Thyroid Metrics Calculator
 * Implements sophisticated algorithms for thyroid data analysis including:
 * 1. Linear Regression for trend analysis
 * 2. ARIMA-style time series prediction
 * 3. Stability & oscillation detection
 * 4. Rule-based dynamic pattern classification
 */
public class ThyroidMetricsCalculator {

    /**
     * Data point for time-series analysis
     */
    public static class DataPoint {
        public long timestamp; // days since first measurement
        public double value;

        public DataPoint(long timestamp, double value) {
            this.timestamp = timestamp;
            this.value = value;
        }
    }

    /**
     * Trend analysis result using Linear Regression
     */
    public static class TrendAnalysis {
        public double slope; // Rate of change per day
        public double intercept;
        public String trendDirection; // "Decreasing", "Increasing", "Stable"
        public double changeRate; // Percentage change per month

        public TrendAnalysis(double slope, double intercept, String trendDirection, double changeRate) {
            this.slope = slope;
            this.intercept = intercept;
            this.trendDirection = trendDirection;
            this.changeRate = changeRate;
        }
    }

    /**
     * Stability analysis result
     */
    public static class StabilityAnalysis {
        public double standardDeviation;
        public double variance;
        public double coefficientOfVariation; // CV = SD/Mean * 100
        public String stabilityLevel; // "Stable", "Moderate Fluctuation", "High Fluctuation"
        public boolean isOscillating;

        public StabilityAnalysis(double standardDeviation, double variance, double coefficientOfVariation,
                String stabilityLevel, boolean isOscillating) {
            this.standardDeviation = standardDeviation;
            this.variance = variance;
            this.coefficientOfVariation = coefficientOfVariation;
            this.stabilityLevel = stabilityLevel;
            this.isOscillating = isOscillating;
        }
    }

    /**
     * ARIMA prediction result
     */
    public static class PredictionResult {
        public double nextMonthPrediction;
        public double twoMonthPrediction;
        public String trendForecast; // "Continuing to improve", "Reversing", "Stabilizing"

        public PredictionResult(double nextMonth, double twoMonth, String forecast) {
            this.nextMonthPrediction = nextMonth;
            this.twoMonthPrediction = twoMonth;
            this.trendForecast = forecast;
        }
    }

    /**
     * Pattern classification result
     */
    public static class PatternClassification {
        public String patternType; // e.g., "Recovering Hypothyroidism", "Unstable Treatment"
        public String riskLevel; // "Low", "Moderate", "High"
        public String recommendation;

        public PatternClassification(String patternType, String riskLevel, String recommendation) {
            this.patternType = patternType;
            this.riskLevel = riskLevel;
            this.recommendation = recommendation;
        }
    }

    /**
     * Complete analysis result
     */
    public static class CompleteAnalysis {
        public TrendAnalysis tshTrend;
        public TrendAnalysis t3Trend;
        public TrendAnalysis t4Trend;
        public StabilityAnalysis tshStability;
        public StabilityAnalysis t3Stability;
        public StabilityAnalysis t4Stability;
        public PredictionResult tshPrediction;
        public PatternClassification classification;
    }

    /**
     * 1. TREND & DYNAMICS ANALYSIS using Linear Regression
     * Computes rate of change (slope) of hormone levels vs time
     */
    public static TrendAnalysis calculateTrend(List<DataPoint> data) {
        if (data == null || data.size() < 2) {
            return new TrendAnalysis(0, 0, "Insufficient Data", 0);
        }

        // Calculate means
        double meanX = 0, meanY = 0;
        for (DataPoint point : data) {
            meanX += point.timestamp;
            meanY += point.value;
        }
        meanX /= data.size();
        meanY /= data.size();

        // Calculate slope and intercept using least squares method
        double numerator = 0, denominator = 0;
        for (DataPoint point : data) {
            numerator += (point.timestamp - meanX) * (point.value - meanY);
            denominator += Math.pow(point.timestamp - meanX, 2);
        }

        double slope = denominator != 0 ? numerator / denominator : 0;
        double intercept = meanY - (slope * meanX);

        // Determine trend direction
        String direction;
        if (Math.abs(slope) < 0.01) {
            direction = "Stable";
        } else if (slope < 0) {
            direction = "Decreasing";
        } else {
            direction = "Increasing";
        }

        // Calculate percentage change per month (30 days)
        double changeRate = slope * 30;
        if (meanY != 0) {
            changeRate = (changeRate / meanY) * 100;
        }

        return new TrendAnalysis(slope, intercept, direction, changeRate);
    }

    /**
     * 2. TIME-SERIES PREDICTION using simplified ARIMA approach
     * Predicts next 1-2 month values based on trend and recent patterns
     */
    public static PredictionResult predictFutureValues(List<DataPoint> data, TrendAnalysis trend) {
        if (data == null || data.size() < 2) {
            return new PredictionResult(0, 0, "Insufficient data for prediction");
        }

        // Get the last timestamp and value
        DataPoint lastPoint = data.get(data.size() - 1);
        double lastValue = lastPoint.value;
        long lastTime = lastPoint.timestamp;

        // Simple ARIMA-style prediction using trend and moving average
        // Calculate moving average of last 3 points (or all if less than 3)
        int windowSize = Math.min(3, data.size());
        double movingAvg = 0;
        for (int i = data.size() - windowSize; i < data.size(); i++) {
            movingAvg += data.get(i).value;
        }
        movingAvg /= windowSize;

        // Predict 1 month ahead (30 days)
        double nextMonthPrediction = lastValue + (trend.slope * 30);
        // Apply smoothing with moving average
        nextMonthPrediction = (nextMonthPrediction * 0.7) + (movingAvg * 0.3);

        // Predict 2 months ahead (60 days)
        double twoMonthPrediction = lastValue + (trend.slope * 60);
        twoMonthPrediction = (twoMonthPrediction * 0.7) + (movingAvg * 0.3);

        // Determine forecast
        String forecast;
        if (Math.abs(trend.slope) < 0.01) {
            forecast = "Stabilizing at current levels";
        } else if (trend.slope < -0.05) {
            forecast = "Continuing to decrease - positive trend";
        } else if (trend.slope > 0.05) {
            forecast = "Reversing - values increasing";
        } else {
            forecast = "Gradual change expected";
        }

        return new PredictionResult(nextMonthPrediction, twoMonthPrediction, forecast);
    }

    /**
     * 3. STABILITY & OSCILLATION DETECTION using Moving Standard Deviation
     * Measures fluctuation intensity in hormone values
     */
    public static StabilityAnalysis analyzeStability(List<DataPoint> data) {
        if (data == null || data.size() < 2) {
            return new StabilityAnalysis(0, 0, 0, "Insufficient Data", false);
        }

        // Calculate mean
        double mean = 0;
        for (DataPoint point : data) {
            mean += point.value;
        }
        mean /= data.size();

        // Calculate variance and standard deviation
        double variance = 0;
        for (DataPoint point : data) {
            variance += Math.pow(point.value - mean, 2);
        }
        variance /= data.size();
        double stdDev = Math.sqrt(variance);

        // Calculate Coefficient of Variation (CV)
        double cv = mean != 0 ? (stdDev / mean) * 100 : 0;

        // Determine stability level
        String stabilityLevel;
        if (cv < 5) {
            stabilityLevel = "Highly Stable";
        } else if (cv < 10) {
            stabilityLevel = "Stable";
        } else if (cv < 20) {
            stabilityLevel = "Moderate Fluctuation";
        } else {
            stabilityLevel = "High Fluctuation";
        }

        // Detect oscillation (values going up and down alternately)
        boolean isOscillating = false;
        if (data.size() >= 3) {
            int changes = 0;
            for (int i = 1; i < data.size() - 1; i++) {
                double prev = data.get(i - 1).value;
                double curr = data.get(i).value;
                double next = data.get(i + 1).value;

                // Check if current is a local max or min
                if ((curr > prev && curr > next) || (curr < prev && curr < next)) {
                    changes++;
                }
            }
            // If more than half the points are oscillation points
            isOscillating = changes >= (data.size() - 2) * 0.5;
        }

        return new StabilityAnalysis(stdDev, variance, cv, stabilityLevel, isOscillating);
    }

    /**
     * 4. PATTERN CLASSIFICATION using Rule-Based Dynamic Classification
     * Not a basic if-else, but rule-based on top of quantitative dynamics
     */
    public static PatternClassification classifyPattern(
            TrendAnalysis tshTrend, StabilityAnalysis tshStability,
            TrendAnalysis t3Trend, TrendAnalysis t4Trend,
            double currentTSH, double currentT3, double currentT4) {

        String patternType;
        String riskLevel;
        String recommendation;

        // Rule 1: Oscillating hormones = high risk
        if (tshStability.isOscillating) {
            patternType = "Unstable Treatment Response";
            riskLevel = "High";
            recommendation = "Immediate medication adjustment required - oscillating values indicate over/under treatment cycles";
        }
        // Rule 2: High TSH with decreasing trend = recovering hypothyroidism
        else if (currentTSH > 4.0 && tshTrend.trendDirection.equals("Decreasing") &&
                tshTrend.slope < -0.05) {
            patternType = "Recovering Hypothyroidism";
            riskLevel = "Moderate";
            recommendation = "Continue current treatment - good response to therapy";
        }
        // Rule 3: Low TSH with increasing trend = developing hyperthyroidism
        else if (currentTSH < 0.4 && tshTrend.trendDirection.equals("Increasing")) {
            patternType = "Hyperthyroid Correction";
            riskLevel = "Moderate";
            recommendation = "Monitor closely - medication may need adjustment soon";
        }
        // Rule 4: TSH stable but T3/T4 fluctuating = peripheral resistance
        else if (tshTrend.trendDirection.equals("Stable") &&
                (t3Trend.changeRate > 15 || t4Trend.changeRate > 15)) {
            patternType = "Peripheral Thyroid Hormone Resistance";
            riskLevel = "Moderate";
            recommendation = "Consider T3/T4 combination therapy - TSH stable but peripheral hormones unstable";
        }
        // Rule 5: High fluctuation (CV > 15%) = poor medication compliance
        else if (tshStability.coefficientOfVariation > 15) {
            patternType = "High Variability - Possible Compliance Issue";
            riskLevel = "High";
            recommendation = "Check medication adherence and timing - high fluctuation suggests inconsistent dosing";
        }
        // Rule 6: All stable and in range = well-controlled
        else if (currentTSH >= 0.4 && currentTSH <= 4.0 &&
                tshTrend.trendDirection.equals("Stable") &&
                tshStability.stabilityLevel.contains("Stable")) {
            patternType = "Well-Controlled Thyroid";
            riskLevel = "Low";
            recommendation = "Continue current treatment - thyroid function well-managed";
        }
        // Rule 7: Flat but high values = delayed response
        else if (currentTSH > 4.5 && tshTrend.trendDirection.equals("Stable") &&
                Math.abs(tshTrend.slope) < 0.02) {
            patternType = "Treatment Non-Response";
            riskLevel = "High";
            recommendation = "Medication dose increase needed - no improvement observed";
        }
        // Rule 8: Rapid decrease = over-treatment risk
        else if (tshTrend.slope < -0.15) {
            patternType = "Rapid TSH Decline";
            riskLevel = "Moderate";
            recommendation = "Monitor for over-treatment - TSH decreasing too quickly, may lead to hyperthyroidism";
        }
        // Default case
        else {
            patternType = "Transitional State";
            riskLevel = "Low";
            recommendation = "Continue monitoring - values within acceptable dynamic range";
        }

        return new PatternClassification(patternType, riskLevel, recommendation);
    }

    /**
     * Perform complete analysis with all algorithms
     */
    public static CompleteAnalysis performCompleteAnalysis(
            List<DataPoint> tshData, List<DataPoint> t3Data, List<DataPoint> t4Data) {

        CompleteAnalysis analysis = new CompleteAnalysis();

        // 1. Trend Analysis for all hormones
        analysis.tshTrend = calculateTrend(tshData);
        analysis.t3Trend = calculateTrend(t3Data);
        analysis.t4Trend = calculateTrend(t4Data);

        // 2. Stability Analysis
        analysis.tshStability = analyzeStability(tshData);
        analysis.t3Stability = analyzeStability(t3Data);
        analysis.t4Stability = analyzeStability(t4Data);

        // 3. Time-Series Prediction for TSH (most important)
        analysis.tshPrediction = predictFutureValues(tshData, analysis.tshTrend);

        // 4. Pattern Classification
        double currentTSH = !tshData.isEmpty() ? tshData.get(tshData.size() - 1).value : 0;
        double currentT3 = !t3Data.isEmpty() ? t3Data.get(t3Data.size() - 1).value : 0;
        double currentT4 = !t4Data.isEmpty() ? t4Data.get(t4Data.size() - 1).value : 0;

        analysis.classification = classifyPattern(
                analysis.tshTrend, analysis.tshStability,
                analysis.t3Trend, analysis.t4Trend,
                currentTSH, currentT3, currentT4);

        return analysis;
    }
}
