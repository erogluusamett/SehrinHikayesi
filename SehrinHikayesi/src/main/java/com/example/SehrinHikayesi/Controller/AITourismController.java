package com.example.SehrinHikayesi.Controller;

import com.example.SehrinHikayesi.DTO.Request.AITourismRequest;
import com.example.SehrinHikayesi.DTO.Response.AITourismResponse;
import com.example.SehrinHikayesi.Service.AbstactService.AbstractClaudeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AITourismController {

    private final AbstractClaudeService claudeService;

    public AITourismController(AbstractClaudeService claudeService) {
        this.claudeService = claudeService;
    }

    @PostMapping("/tourism")
    public ResponseEntity<AITourismResponse> askTourism(@RequestBody AITourismRequest request) {
        AITourismResponse response = claudeService.askTourism(request.getQuestion());
        return ResponseEntity.ok(response);
    }
}