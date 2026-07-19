package com.example.SehrinHikayesi.Service.AbstactService;

import com.example.SehrinHikayesi.DTO.Response.AITourismResponse;

public interface AbstractClaudeService {
    AITourismResponse askTourism(String question);
}