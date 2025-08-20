package com.cla.service;

import com.cla.dto.AppointmentRequest;
import com.cla.dto.AppointmentResponse;
import com.cla.entity.Appointment;
import com.cla.entity.Client;
import com.cla.entity.Lawyer;
import com.cla.exception.AppointmentException;
import com.cla.exception.ResourceNotFoundException;
import com.cla.repository.AppointmentRepository;
import com.cla.repository.ClientRepository;
import com.cla.repository.LawyerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;
    
    @Mock
    private LawyerRepository lawyerRepository;
    
    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    private Lawyer lawyer;
    private Client client;
    private AppointmentRequest appointmentRequest;
    private Appointment appointment;

    @BeforeEach
    void setUp() {
        lawyer = new Lawyer();
        lawyer.setId(1L);
        lawyer.setName("John Lawyer");
        lawyer.setEmail("john@law.com");

        client = new Client();
        client.setId(1L);
        client.setName("Jane Client");
        client.setEmail("jane@client.com");

        appointmentRequest = new AppointmentRequest();
        appointmentRequest.setLawyerId(1L);
        appointmentRequest.setClientId(1L);
        appointmentRequest.setStartTime(LocalDateTime.now().plusDays(1));
        appointmentRequest.setEndTime(LocalDateTime.now().plusDays(1).plusHours(1));
        appointmentRequest.setDescription("Legal consultation");

        appointment = new Appointment();
        appointment.setId(1L);
        appointment.setLawyer(lawyer);
        appointment.setClient(client);
        appointment.setStartTime(appointmentRequest.getStartTime());
        appointment.setEndTime(appointmentRequest.getEndTime());
        appointment.setDescription(appointmentRequest.getDescription());
        appointment.setStatus(Appointment.AppointmentStatus.SCHEDULED);
    }

    @Test
    void scheduleAppointment_Success() {
        when(lawyerRepository.findById(1L)).thenReturn(Optional.of(lawyer));
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(appointmentRepository.findConflictingAppointments(any(), any(), any())).thenReturn(Collections.emptyList());
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);

        AppointmentResponse response = appointmentService.scheduleAppointment(appointmentRequest);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("John Lawyer", response.getLawyerName());
        assertEquals("Jane Client", response.getClientName());
        verify(appointmentRepository).save(any(Appointment.class));
    }

    @Test
    void scheduleAppointment_LawyerNotFound() {
        when(lawyerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, 
            () -> appointmentService.scheduleAppointment(appointmentRequest));
    }

    @Test
    void scheduleAppointment_PastTime() {
        appointmentRequest.setStartTime(LocalDateTime.now().minusHours(1));
        
        assertThrows(AppointmentException.class, 
            () -> appointmentService.scheduleAppointment(appointmentRequest));
    }

    @Test
    void cancelAppointment_Success() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);

        appointmentService.cancelAppointment(1L);

        verify(appointmentRepository).save(any(Appointment.class));
    }

    @Test
    void cancelAppointment_NotFound() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, 
            () -> appointmentService.cancelAppointment(1L));
    }

    @Test
    void rescheduleAppointment_Success() {
        LocalDateTime newStartTime = LocalDateTime.now().plusDays(2);
        LocalDateTime newEndTime = LocalDateTime.now().plusDays(2).plusHours(1);
        
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.findConflictingAppointments(any(), any(), any())).thenReturn(Collections.emptyList());
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);

        AppointmentResponse response = appointmentService.rescheduleAppointment(1L, newStartTime, newEndTime);

        assertNotNull(response);
        verify(appointmentRepository).save(any(Appointment.class));
    }
}