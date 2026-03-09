package com.hospital.service;

import com.hospital.dto.request.ThyroidDataRequest;
import com.hospital.dto.response.ThyroidAnalysisResponse;
import org.springframework.web.multipart.MultipartFile;

public interface ThyroidAnalysisService {
    ThyroidAnalysisResponse analyzeThyroidData(ThyroidDataRequest request);
    ThyroidAnalysisResponse analyzeFromFile(MultipartFile file);
}
