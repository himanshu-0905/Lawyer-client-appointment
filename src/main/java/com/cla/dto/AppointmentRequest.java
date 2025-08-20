package com.cla.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Future;
import java.time.LocalDateTime;

@Data
public class AppointmentRequest {
    @NotNull(message = "Lawyer ID is required")
    private Long lawyerId;
    
    @NotNull(message = "Client ID is required")
    private Long clientId;
    
    @NotNull(message = "Start time is required")
    @Future(message = "Start time must be in the future")
    private LocalDateTime startTime;
    
    @NotNull(message = "End time is required")
    @Future(message = "End time must be in the future")
    private LocalDateTime endTime;
    
    private String description;
}