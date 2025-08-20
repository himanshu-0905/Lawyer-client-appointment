package com.cla;

import com.cla.dto.AppointmentRequest;
import com.cla.dto.ClientRequest;
import com.cla.dto.LawyerRequest;
import com.cla.entity.Client;
import com.cla.entity.Lawyer;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
class ClaApplicationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullAppointmentWorkflow() throws Exception {
        // Create Lawyer
        LawyerRequest lawyerRequest = new LawyerRequest();
        lawyerRequest.setName("John Lawyer");
        lawyerRequest.setEmail("john@law.com");
        lawyerRequest.setSpecialization("Criminal Law");

        String lawyerResponse = mockMvc.perform(post("/api/lawyers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(lawyerRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Lawyer lawyer = objectMapper.readValue(lawyerResponse, Lawyer.class);

        // Create Client
        ClientRequest clientRequest = new ClientRequest();
        clientRequest.setName("Jane Client");
        clientRequest.setEmail("jane@client.com");
        clientRequest.setPhone("123-456-7890");

        String clientResponse = mockMvc.perform(post("/api/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(clientRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Client client = objectMapper.readValue(clientResponse, Client.class);

        // Add Availability
        LocalDateTime availabilityStart = LocalDateTime.now().plusDays(1);
        LocalDateTime availabilityEnd = LocalDateTime.now().plusDays(1).plusHours(8);

        mockMvc.perform(post("/api/lawyers/" + lawyer.getId() + "/availabilities")
                .param("startTime", availabilityStart.toString())
                .param("endTime", availabilityEnd.toString()))
                .andExpect(status().isCreated());

        // Schedule Appointment
        AppointmentRequest appointmentRequest = new AppointmentRequest();
        appointmentRequest.setLawyerId(lawyer.getId());
        appointmentRequest.setClientId(client.getId());
        appointmentRequest.setStartTime(LocalDateTime.now().plusDays(1).plusHours(2));
        appointmentRequest.setEndTime(LocalDateTime.now().plusDays(1).plusHours(3));
        appointmentRequest.setDescription("Legal consultation");

        mockMvc.perform(post("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(appointmentRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.lawyerName").value("John Lawyer"))
                .andExpect(jsonPath("$.clientName").value("Jane Client"));

        // Get Appointments
        mockMvc.perform(get("/api/appointments")
                .param("lawyerId", lawyer.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lawyerName").value("John Lawyer"));
    }
}