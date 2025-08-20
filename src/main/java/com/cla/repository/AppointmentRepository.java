package com.cla.repository;

import com.cla.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    List<Appointment> findByLawyerIdAndStatus(Long lawyerId, Appointment.AppointmentStatus status);
    
    List<Appointment> findByClientIdAndStatus(Long clientId, Appointment.AppointmentStatus status);
    
    @Query("SELECT a FROM Appointment a WHERE a.lawyer.id = :lawyerId AND a.status = 'SCHEDULED' AND " +
           "((a.startTime <= :endTime AND a.endTime >= :startTime))")
    List<Appointment> findConflictingAppointments(Long lawyerId, LocalDateTime startTime, LocalDateTime endTime);
}