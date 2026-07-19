package com.example.SehrinHikayesi.DTO.Response;

import java.util.List;

public class AITourismResponse {

    private String answer;
    private List<TourismCityResult> cities;

    public AITourismResponse() {
    }

    public AITourismResponse(String answer, List<TourismCityResult> cities) {
        this.answer = answer;
        this.cities = cities;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public List<TourismCityResult> getCities() {
        return cities;
    }

    public void setCities(List<TourismCityResult> cities) {
        this.cities = cities;
    }
}