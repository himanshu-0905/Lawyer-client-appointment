package com.cla.repository;

import com.cla.entity.Availability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;

public interface AvailabilityRepository extends JpaRepository<Availability, Long> {
    
    @Query("SELECT a FROM Availability a WHERE a.lawyer.id = :lawyerId AND a.isAvailable = true AND a.startTime >= :startTime")
    List<Availability> findAvailableSlotsByLawyerId(Long lawyerId, LocalDateTime startTime);
}