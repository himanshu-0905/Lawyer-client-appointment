package com.cla.controller;

import com.cla.dto.AppointmentRequest;
import com.cla.dto.AppointmentResponse;
import com.cla.service.AppointmentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AppointmentController.class)
@ActiveProfiles("test")
class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AppointmentService appointmentService;

    @Autowired
    private ObjectMapper objectMapper;

    private AppointmentRequest appointmentRequest;
    private AppointmentResponse appointmentResponse;

    @BeforeEach
    void setUp() {
        appointmentRequest = new AppointmentRequest();
        appointmentRequest.setLawyerId(1L);
        appointmentRequest.setClientId(1L);
        appointmentRequest.setStartTime(LocalDateTime.now().plusDays(1));
        appointmentRequest.setEndTime(LocalDateTime.now().plusDays(1).plusHours(1));
        appointmentRequest.setDescription("Legal consultation");

        appointmentResponse = new AppointmentResponse();
        appointmentResponse.setId(1L);
        appointmentResponse.setLawyerName("John Lawyer");
        appointmentResponse.setClientName("Jane Client");
        appointmentResponse.setStartTime(appointmentRequest.getStartTime());
        appointmentResponse.setEndTime(appointmentRequest.getEndTime());
        appointmentResponse.setDescription("Legal consultation");
        appointmentResponse.setStatus("SCHEDULED");
    }

    @Test
    void scheduleAppointment_Success() throws Exception {
        when(appointmentService.scheduleAppointment(any(AppointmentRequest.class)))
                .thenReturn(appointmentResponse);

        mockMvc.perform(post("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(appointmentRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.lawyerName").value("John Lawyer"))
                .andExpect(jsonPath("$.clientName").value("Jane Client"));

        verify(appointmentService).scheduleAppointment(any(AppointmentRequest.class));
    }

    @Test
    void getAppointments_Success() throws Exception {
        when(appointmentService.getAppointments(1L, null))
                .thenReturn(Arrays.asList(appointmentResponse));

        mockMvc.perform(get("/api/appointments")
                .param("lawyerId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].lawyerName").value("John Lawyer"));

        verify(appointmentService).getAppointments(1L, null);
    }

    @Test
    void cancelAppointment_Success() throws Exception {
        doNothing().when(appointmentService).cancelAppointment(1L);

        mockMvc.perform(delete("/api/appointments/1"))
                .andExpect(status().isNoContent());

        verify(appointmentService).cancelAppointment(1L);
    }

    @Test
    void getLawyerAvailabilities_Success() throws Exception {
        when(appointmentService.getLawyerAvailabilities(1L))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/appointments/lawyers/1/availabilities"))
                .andExpect(status().isOk());

        verify(appointmentService).getLawyerAvailabilities(1L);
    }
}