package com.cla.dto;

import com.cla.entity.Appointment;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AppointmentResponse {
    private Long id;
    private String lawyerName;
    private String clientName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String description;
    private String status;
    
    public static AppointmentResponse from(Appointment appointment) {
        AppointmentResponse response = new AppointmentResponse();
        response.setId(appointment.getId());
        response.setLawyerName(appointment.getLawyer() != null ? appointment.getLawyer().getName() : "Unknown");
        response.setClientName(appointment.getClient() != null ? appointment.getClient().getName() : "Unknown");
        response.setStartTime(appointment.getStartTime());
        response.setEndTime(appointment.getEndTime());
        response.setDescription(appointment.getDescription());
        response.setStatus(appointment.getStatus().name());
        return response;
    }
}