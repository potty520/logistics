package com.logistics.dto;

import lombok.Data;

@Data
public class StatusRequest {
    private String status;
    private Long vehicleId;
    private Long driverId;
    private String location;
    private String description;
    private String operator;
}
