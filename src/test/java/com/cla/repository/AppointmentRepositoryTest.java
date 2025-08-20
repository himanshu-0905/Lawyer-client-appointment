package com.cla.repository;

import com.cla.entity.Appointment;
import com.cla.entity.Client;
import com.cla.entity.Lawyer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class AppointmentRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AppointmentRepository appointmentRepository;

    private Lawyer lawyer;
    private Client client;
    private Appointment appointment;

    @BeforeEach
    void setUp() {
        lawyer = new Lawyer();
        lawyer.setName("John Lawyer");
        lawyer.setEmail("john@law.com");
        lawyer.setSpecialization("Criminal Law");
        lawyer = entityManager.persistAndFlush(lawyer);

        client = new Client();
        client.setName("Jane Client");
        client.setEmail("jane@client.com");
        client.setPhone("123-456-7890");
        client = entityManager.persistAndFlush(client);

        appointment = new Appointment();
        appointment.setLawyer(lawyer);
        appointment.setClient(client);
        appointment.setStartTime(LocalDateTime.now().plusDays(1));
        appointment.setEndTime(LocalDateTime.now().plusDays(1).plusHours(1));
        appointment.setDescription("Legal consultation");
        appointment.setStatus(Appointment.AppointmentStatus.SCHEDULED);
        appointment = entityManager.persistAndFlush(appointment);
    }

    @Test
    void findByLawyerIdAndStatus_Success() {
        List<Appointment> appointments = appointmentRepository
                .findByLawyerIdAndStatus(lawyer.getId(), Appointment.AppointmentStatus.SCHEDULED);

        assertNotNull(appointments);
        assertEquals(1, appointments.size());
        assertEquals(appointment.getId(), appointments.get(0).getId());
    }

    @Test
    void findByClientIdAndStatus_Success() {
        List<Appointment> appointments = appointmentRepository
                .findByClientIdAndStatus(client.getId(), Appointment.AppointmentStatus.SCHEDULED);

        assertNotNull(appointments);
        assertEquals(1, appointments.size());
        assertEquals(appointment.getId(), appointments.get(0).getId());
    }

    @Test
    void findConflictingAppointments_Success() {
        LocalDateTime conflictStart = appointment.getStartTime().minusMinutes(30);
        LocalDateTime conflictEnd = appointment.getEndTime().minusMinutes(30);

        List<Appointment> conflicts = appointmentRepository
                .findConflictingAppointments(lawyer.getId(), conflictStart, conflictEnd);

        assertNotNull(conflicts);
        assertEquals(1, conflicts.size());
        assertEquals(appointment.getId(), conflicts.get(0).getId());
    }

    @Test
    void findConflictingAppointments_NoConflict() {
        LocalDateTime noConflictStart = appointment.getEndTime().plusHours(1);
        LocalDateTime noConflictEnd = appointment.getEndTime().plusHours(2);

        List<Appointment> conflicts = appointmentRepository
                .findConflictingAppointments(lawyer.getId(), noConflictStart, noConflictEnd);

        assertNotNull(conflicts);
        assertTrue(conflicts.isEmpty());
    }
}