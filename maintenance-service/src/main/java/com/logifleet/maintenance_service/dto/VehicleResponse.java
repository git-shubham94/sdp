package com.logifleet.maintenance_service.dto;

public class VehicleResponse {

    private Long id;
    private String registrationNumber;
    private String model;
    private String status;
    private String location;

    public VehicleResponse() {
    }

    public VehicleResponse(Long id, String registrationNumber,
                           String model, String status, String location) {
        this.id = id;
        this.registrationNumber = registrationNumber;
        this.model = model;
        this.status = status;
        this.location = location;
    }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getRegistrationNumber() { return registrationNumber; }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getModel() { return model; }

    public void setModel(String model) { this.model = model; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    public String getLocation() { return location; }

    public void setLocation(String location) { this.location = location; }
}