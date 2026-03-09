package com.hospital.controller;

import com.hospital.dto.request.ChatRequest;
import com.hospital.dto.request.ThyroidDataRequest;
import com.hospital.dto.response.ChatResponse;
import com.hospital.dto.response.ThyroidAnalysisResponse;
import com.hospital.service.OllamaService;
import com.hospital.service.ThyroidAnalysisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/thyroid")
public class ThyroidChatbotController {

    private static final Logger logger = LoggerFactory.getLogger(ThyroidChatbotController.class);

    @Autowired
    private OllamaService ollamaService;

    @Autowired
    private ThyroidAnalysisService thyroidAnalysisService;

    @PostMapping("/chat")
    public ResponseEntity<?> chat(@Valid @RequestBody ChatRequest request) {
        try {
            logger.info("Received chat request: {}", request.getMessage());
            ChatResponse response = ollamaService.chat(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error processing chat request: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while processing your request: " + e.getMessage());
        }
    }

    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeThyroidData(@Valid @RequestBody ThyroidDataRequest request) {
        try {
            logger.info("Received thyroid data analysis request with {} readings", 
                       request.getReadings() != null ? request.getReadings().size() : 0);
            
            ThyroidAnalysisResponse response = thyroidAnalysisService.analyzeThyroidData(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid request: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid request: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Error analyzing thyroid data: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while analyzing thyroid data: " + e.getMessage());
        }
    }

    @PostMapping("/analyze-file")
    public ResponseEntity<?> analyzeFromFile(@RequestParam("file") MultipartFile file) {
        try {
            logger.info("Received file upload: {}", file.getOriginalFilename());
            
            if (file.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Please upload a valid file");
            }
            
            // Check file type (CSV)
            String filename = file.getOriginalFilename();
            if (filename == null || !filename.toLowerCase().endsWith(".csv")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Please upload a CSV file. Format: Date,TSH,T3,T4");
            }
            
            ThyroidAnalysisResponse response = thyroidAnalysisService.analyzeFromFile(file);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error analyzing file: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while analyzing the file: " + e.getMessage());
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok("Thyroid Chatbot Service is running");
    }
}
