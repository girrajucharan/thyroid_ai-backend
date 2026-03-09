package com.hospital.service;

import com.hospital.dto.request.ChatRequest;
import com.hospital.dto.response.ChatResponse;

public interface OllamaService {
    ChatResponse chat(ChatRequest request);
    String analyzeThyroidData(String data);
}
