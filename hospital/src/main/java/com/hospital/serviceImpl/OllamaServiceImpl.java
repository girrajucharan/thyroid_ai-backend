package com.hospital.serviceImpl;

import com.hospital.dto.request.ChatRequest;
import com.hospital.dto.response.ChatResponse;
import com.hospital.service.OllamaService;
import com.hospital.util.ThyroidMetricsCalculator;
import com.hospital.util.ThyroidMetricsCalculator.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.text.SimpleDateFormat;
import java.text.ParseException;

@Service
public class OllamaServiceImpl implements OllamaService {

    private static final Logger logger = LoggerFactory.getLogger(OllamaServiceImpl.class);

    @Value("${ollama.base.url:http://localhost:11434}")
    private String ollamaBaseUrl;

    @Value("${ollama.model:llama2}")
    private String ollamaModel;

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String SYSTEM_PROMPT = "You are a professional thyroid specialist doctor. Your expertise is in thyroid health, "
            +
            "including TSH, T3, T4 levels, thyroid disorders (hypothyroidism, hyperthyroidism, thyroiditis, etc.), " +
            "thyroid medications, and thyroid-related symptoms and treatments. " +
            "\n\nIMPORTANT RULES:" +
            "\n1. ONLY answer questions related to thyroid health, endocrinology, and related medical topics" +
            "\n2. If asked about coding, writing programs, unrelated topics, or non-medical advice, respond with: " +
            "'I apologize, but I can only provide professional medical consultation regarding thyroid health and related endocrine conditions. "
            +
            "Please ask questions about thyroid function, TSH, T3, T4 levels, thyroid disorders, or related symptoms.'"
            +
            "\n3. Provide evidence-based medical information" +
            "\n4. Always recommend consulting with a healthcare provider for personalized medical advice" +
            "\n5. Analyze thyroid lab results professionally when provided" +
            "\n6. Explain medical terms in patient-friendly language when appropriate";

    @Override
    public ChatResponse chat(ChatRequest request) {
        try {
            // Validate if question is medical/thyroid-related
            if (!isValidMedicalQuery(request.getMessage())) {
                return new ChatResponse(
                        "I apologize, but I can only provide professional medical consultation regarding thyroid health "
                                +
                                "and related endocrine conditions. Please ask questions about thyroid function, TSH, T3, T4 levels, "
                                +
                                "thyroid disorders, or related symptoms.",
                        request.getSessionId() != null ? request.getSessionId() : UUID.randomUUID().toString(),
                        false);
            }

            String fullPrompt = SYSTEM_PROMPT + "\n\nPatient Question: " + request.getMessage();

            Map<String, Object> ollamaRequest = new HashMap<>();
            ollamaRequest.put("model", ollamaModel);
            ollamaRequest.put("prompt", fullPrompt);
            ollamaRequest.put("stream", false);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(ollamaRequest, headers);

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    ollamaBaseUrl + "/api/generate",
                    HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<Map<String, Object>>() {
                    });

            String aiResponse = (String) response.getBody().get("response");
            String sessionId = request.getSessionId() != null ? request.getSessionId() : UUID.randomUUID().toString();

            return new ChatResponse(aiResponse, sessionId, true);

        } catch (Exception e) {
            logger.error("Error communicating with Ollama: ", e);
            return new ChatResponse(
                    "I apologize, but I'm experiencing technical difficulties. Please try again later or consult with your healthcare provider directly.",
                    request.getSessionId() != null ? request.getSessionId() : UUID.randomUUID().toString(),
                    false);
        }
    }

    @Override
    public String analyzeThyroidData(String data) {
        try {
            logger.info("Starting thyroid data analysis. Data length: " + data.length());
            logger.info("First 200 characters: " + data.substring(0, Math.min(200, data.length())));

            // Build analysis prompt for Ollama WITHOUT parsing (let Ollama do the work)
            String ollamaPrompt = SYSTEM_PROMPT +
                    "\n\nI have received thyroid lab results in CSV format. Please analyze this data comprehensively.\n\n"
                    +
                    "RAW DATA:\n" +
                    data +
                    "\n\nPlease provide a detailed professional analysis in PLAIN TEXT format (NO markdown symbols).\n\n"
                    +
                    "Your analysis should include:\n" +
                    "1. TREND & DYNAMICS ANALYSIS:\n" +
                    "   - Calculate and explain the TSH trend (increasing/decreasing/stable)\n" +
                    "   - Analyze T3 and T4 trends over time\n" +
                    "   - Explain what these trends mean clinically\n\n" +
                    "2. TIME-SERIES PREDICTION:\n" +
                    "   - Predict future TSH values for 1-2 months ahead based on current trends\n" +
                    "   - Explain whether the trend will continue, stabilize, or reverse\n\n" +
                    "3. STABILITY & OSCILLATION:\n" +
                    "   - Assess if hormone levels are stable or fluctuating\n" +
                    "   - Identify any concerning oscillations\n" +
                    "   - Explain clinical significance of variations\n\n" +
                    "4. PATTERN CLASSIFICATION:\n" +
                    "   -Identify the thyroid condition pattern (recovering hypothyroidism, unstable treatment, etc.)\n"
                    +
                    "   - Assess risk level\n" +
                    "   - Provide specific recommendations\n\n" +
                    "5. CLINICAL RECOMMENDATIONS:\n" +
                    "   - Medication adjustments if needed\n" +
                    "   - Follow-up recommendations\n" +
                    "   - Lifestyle advice\n\n" +
                    "Format your response in clear sections using CAPITAL LETTERS for headings. " +
                    "Do NOT use #, *, **, or - symbols. Write in professional medical language.";

            logger.info("Sending request to Ollama...");

            Map<String, Object> ollamaRequest = new HashMap<>();
            ollamaRequest.put("model", ollamaModel);
            ollamaRequest.put("prompt", ollamaPrompt);
            ollamaRequest.put("stream", false);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(ollamaRequest, headers);

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    ollamaBaseUrl + "/api/generate",
                    HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<Map<String, Object>>() {
                    });

            String result = (String) response.getBody().get("response");
            logger.info("Analysis completed successfully. Response length: " + result.length());

            return result;

        } catch (Exception e) {
            logger.error("Error analyzing thyroid data: ", e);
            e.printStackTrace();
            return "Error performing analysis: " + e.getMessage() +
                    "\n\nPlease ensure:\n1. Backend server is running\n2. Ollama is running on localhost:11434\n3. CSV has Date,TSH,T3,T4 format";
        }
    }

    /**
     * Parse CSV data and perform complete analysis using all advanced algorithms
     */
    private CompleteAnalysis parseAndAnalyzeData(String csvData) throws ParseException {
        List<DataPoint> tshData = new ArrayList<>();
        List<DataPoint> t3Data = new ArrayList<>();
        List<DataPoint> t4Data = new ArrayList<>();

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String[] lines = csvData.split("\n");

        Date firstDate = null;

        for (int i = 1; i < lines.length; i++) { // Skip header
            String line = lines[i].trim();
            if (line.isEmpty())
                continue;

            String[] values = line.split(",");
            if (values.length < 4)
                continue;

            try {
                Date date = dateFormat.parse(values[0].trim());
                if (firstDate == null)
                    firstDate = date;

                long daysSinceFirst = (date.getTime() - firstDate.getTime()) / (1000 * 60 * 60 * 24);

                double tsh = Double.parseDouble(values[1].trim());
                double t3 = Double.parseDouble(values[2].trim());
                double t4 = Double.parseDouble(values[3].trim());

                tshData.add(new DataPoint(daysSinceFirst, tsh));
                t3Data.add(new DataPoint(daysSinceFirst, t3));
                t4Data.add(new DataPoint(daysSinceFirst, t4));
            } catch (Exception e) {
                logger.warn("Skipping invalid line: " + line);
            }
        }

        return ThyroidMetricsCalculator.performCompleteAnalysis(tshData, t3Data, t4Data);
    }

    /**
     * Interpret trend analysis results
     */
    private String interpretTrend(TrendAnalysis trend, String hormone) {
        if (trend.trendDirection.equals("Decreasing") && hormone.equals("TSH")) {
            return "TSH is decreasing which indicates improving thyroid function or response to treatment";
        } else if (trend.trendDirection.equals("Increasing") && hormone.equals("TSH")) {
            return "TSH is increasing which may indicate worsening hypothyroidism or inadequate treatment";
        } else if (trend.trendDirection.equals("Stable")) {
            return "Levels are stable - indicates consistent treatment response";
        }
        return "Trend requires clinical correlation";
    }

    /**
     * Interpret stability analysis results
     */
    private String interpretStability(StabilityAnalysis stability) {
        if (stability.isOscillating) {
            return "CRITICAL: Oscillating values suggest alternating over/under treatment - medication adjustment needed";
        } else if (stability.coefficientOfVariation > 15) {
            return "High variability detected - may indicate medication compliance issues or dose timing problems";
        } else if (stability.stabilityLevel.contains("Stable")) {
            return "Consistent values indicate good medication adherence and stable disease state";
        }
        return "Moderate fluctuation within acceptable range";
    }

    private boolean isValidMedicalQuery(String message) {
        String lowerMessage = message.toLowerCase();

        // Check for non-medical keywords
        String[] invalidKeywords = {
                "write code", "python code", "javascript", "programming",
                "write a program", "create app", "build software", "coding",
                "recipe", "cooking", "travel", "movie", "game", "sports",
                "stock market", "investment", "business idea"
        };

        for (String keyword : invalidKeywords) {
            if (lowerMessage.contains(keyword)) {
                return false;
            }
        }

        // Check for medical/thyroid keywords (if present, likely valid)
        String[] medicalKeywords = {
                "thyroid", "tsh", "t3", "t4", "hypothyroid", "hyperthyroid",
                "hormone", "endocrine", "goiter", "thyroiditis", "grave",
                "hashimoto", "levothyroxine", "synthroid", "symptom",
                "doctor", "medical", "health", "diagnosis", "treatment"
        };

        for (String keyword : medicalKeywords) {
            if (lowerMessage.contains(keyword)) {
                return true;
            }
        }

        // If no clear indicators, allow but will be filtered by AI's system prompt
        return true;
    }
}
