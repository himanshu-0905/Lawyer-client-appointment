package com.cla.dto;

import com.cla.entity.Availability;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AvailabilityResponse {
    private Long id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Boolean isAvailable;
    
    public static AvailabilityResponse from(Availability availability) {
        if (availability == null) return null;
        
        AvailabilityResponse response = new AvailabilityResponse();
        response.setId(availability.getId());
        response.setStartTime(availability.getStartTime());
        response.setEndTime(availability.getEndTime());
        response.setIsAvailable(availability.isAvailable());
        return response;
    }
}