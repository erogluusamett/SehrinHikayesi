package com.example.SehrinHikayesi.DTO.Response;

public class TourismCityResult {

    private String city;
    private String reason;
    private String tip;

    public TourismCityResult() {
    }

    public TourismCityResult(String city, String reason, String tip) {
        this.city = city;
        this.reason = reason;
        this.tip = tip;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getTip() {
        return tip;
    }

    public void setTip(String tip) {
        this.tip = tip;
    }
}