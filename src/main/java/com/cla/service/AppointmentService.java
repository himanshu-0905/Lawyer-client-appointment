package com.cla.service;

import com.cla.dto.AppointmentRequest;
import com.cla.dto.AppointmentResponse;
import com.cla.dto.AvailabilityResponse;
import com.cla.entity.*;
import com.cla.exception.AppointmentException;
import com.cla.exception.ResourceNotFoundException;
import com.cla.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AppointmentService {
    
    private final AppointmentRepository appointmentRepository;
    private final LawyerRepository lawyerRepository;
    private final ClientRepository clientRepository;
    private final AvailabilityRepository availabilityRepository;
    
    @Transactional(readOnly = true)
    public List<AvailabilityResponse> getLawyerAvailabilities(Long lawyerId) {
        if (!lawyerRepository.existsById(lawyerId)) {
            throw new ResourceNotFoundException("Lawyer not found with id: " + lawyerId);
        }
        
        return availabilityRepository.findAvailableSlotsByLawyerId(lawyerId, LocalDateTime.now())
                .stream()
                .map(AvailabilityResponse::from)
                .collect(Collectors.toList());
    }
    
    public AppointmentResponse scheduleAppointment(AppointmentRequest request) {
        validateAppointmentTime(request);
        
        Lawyer lawyer = lawyerRepository.findById(request.getLawyerId())
                .orElseThrow(() -> new ResourceNotFoundException("Lawyer not found"));
        
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));
        
        checkForConflicts(request.getLawyerId(), request.getStartTime(), request.getEndTime());
        
        Appointment appointment = new Appointment();
        appointment.setLawyer(lawyer);
        appointment.setClient(client);
        appointment.setStartTime(request.getStartTime());
        appointment.setEndTime(request.getEndTime());
        appointment.setDescription(request.getDescription());
        
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }
    
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAppointments(Long lawyerId, Long clientId) {
        List<Appointment> appointments;
        
        if (lawyerId != null) {
            appointments = appointmentRepository.findByLawyerIdAndStatus(lawyerId, Appointment.AppointmentStatus.SCHEDULED);
        } else if (clientId != null) {
            appointments = appointmentRepository.findByClientIdAndStatus(clientId, Appointment.AppointmentStatus.SCHEDULED);
        } else {
            throw new AppointmentException("Either lawyerId or clientId must be provided");
        }
        
        return appointments.stream()
                .map(AppointmentResponse::from)
                .collect(Collectors.toList());
    }
    
    public void cancelAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        
        if (appointment.getStatus().equals(Appointment.AppointmentStatus.CANCELLED)) {
            throw new AppointmentException("Appointment is already cancelled");
        }
        
        appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
    }
    
    public AppointmentResponse rescheduleAppointment(Long appointmentId, LocalDateTime newStartTime, LocalDateTime newEndTime) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        
        if (!appointment.getStatus().equals(Appointment.AppointmentStatus.SCHEDULED)) {
            throw new AppointmentException("Only scheduled appointments can be rescheduled");
        }
        
        validateRescheduleTime(newStartTime, newEndTime);
        checkForConflicts(appointment.getLawyer().getId(), newStartTime, newEndTime, appointmentId);
        
        appointment.setStartTime(newStartTime);
        appointment.setEndTime(newEndTime);
        
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }
    
    private void validateAppointmentTime(AppointmentRequest request) {
        if (request.getStartTime().isBefore(LocalDateTime.now())) {
            throw new AppointmentException("Appointment cannot be scheduled in the past");
        }
        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new AppointmentException("End time must be after start time");
        }
    }
    
    private void validateRescheduleTime(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime.isBefore(LocalDateTime.now())) {
            throw new AppointmentException("Appointment cannot be rescheduled to the past");
        }
        if (endTime.isBefore(startTime)) {
            throw new AppointmentException("End time must be after start time");
        }
    }
    
    private void checkForConflicts(Long lawyerId, LocalDateTime startTime, LocalDateTime endTime) {
        List<Appointment> conflicts = appointmentRepository.findConflictingAppointments(lawyerId, startTime, endTime);
        if (!conflicts.isEmpty()) {
            throw new AppointmentException("Lawyer is not available at the requested time");
        }
    }
    
    private void checkForConflicts(Long lawyerId, LocalDateTime startTime, LocalDateTime endTime, Long excludeAppointmentId) {
        List<Appointment> conflicts = appointmentRepository.findConflictingAppointments(lawyerId, startTime, endTime)
                .stream()
                .filter(a -> !a.getId().equals(excludeAppointmentId))
                .collect(Collectors.toList());
        
        if (!conflicts.isEmpty()) {
            throw new AppointmentException("Lawyer is not available at the requested time");
        }
    }
}