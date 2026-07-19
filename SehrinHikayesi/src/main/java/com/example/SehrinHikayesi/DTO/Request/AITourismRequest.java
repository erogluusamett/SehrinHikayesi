package com.example.SehrinHikayesi.DTO.Request;

public class AITourismRequest {

    private String question;

    public AITourismRequest() {
    }

    public AITourismRequest(String question) {
        this.question = question;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }
}