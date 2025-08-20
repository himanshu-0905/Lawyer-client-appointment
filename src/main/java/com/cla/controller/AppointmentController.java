package com.cla.controller;

import com.cla.dto.AppointmentRequest;
import com.cla.dto.AppointmentResponse;
import com.cla.dto.AvailabilityResponse;
import com.cla.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {
    
    private final AppointmentService appointmentService;
    
    @GetMapping("/lawyers/{lawyerId}/availabilities")
    public ResponseEntity<List<AvailabilityResponse>> getLawyerAvailabilities(@PathVariable Long lawyerId) {
        return ResponseEntity.ok(appointmentService.getLawyerAvailabilities(lawyerId));
    }
    
    @PostMapping
    public ResponseEntity<AppointmentResponse> scheduleAppointment(@Valid @RequestBody AppointmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appointmentService.scheduleAppointment(request));
    }
    
    @GetMapping
    public ResponseEntity<List<AppointmentResponse>> getAppointments(
            @RequestParam(required = false) Long lawyerId,
            @RequestParam(required = false) Long clientId) {
        return ResponseEntity.ok(appointmentService.getAppointments(lawyerId, clientId));
    }
    
    @DeleteMapping("/{appointmentId}")
    public ResponseEntity<Void> cancelAppointment(@PathVariable Long appointmentId) {
        appointmentService.cancelAppointment(appointmentId);
        return ResponseEntity.noContent().build();
    }
    
    @PutMapping("/{appointmentId}/reschedule")
    public ResponseEntity<AppointmentResponse> rescheduleAppointment(
            @PathVariable Long appointmentId,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        return ResponseEntity.ok(appointmentService.rescheduleAppointment(appointmentId, startTime, endTime));
    }
}