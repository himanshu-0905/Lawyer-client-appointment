package com.cla.service;

import com.cla.dto.LawyerRequest;
import com.cla.entity.Availability;
import com.cla.entity.Lawyer;
import com.cla.exception.ResourceNotFoundException;
import com.cla.repository.AvailabilityRepository;
import com.cla.repository.LawyerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LawyerService {
    
    private final LawyerRepository lawyerRepository;
    private final AvailabilityRepository availabilityRepository;
    
    public Lawyer createLawyer(LawyerRequest request) {
        Lawyer lawyer = new Lawyer();
        lawyer.setName(request.getName());
        lawyer.setEmail(request.getEmail());
        lawyer.setSpecialization(request.getSpecialization());
        return lawyerRepository.save(lawyer);
    }
    
    @Transactional(readOnly = true)
    public List<Lawyer> getAllLawyers() {
        return lawyerRepository.findAll();
    }
    
    public Availability addAvailability(Long lawyerId, LocalDateTime startTime, LocalDateTime endTime) {
        Lawyer lawyer = lawyerRepository.findById(lawyerId)
                .orElseThrow(() -> new ResourceNotFoundException("Lawyer not found with id: " + lawyerId));
        
        Availability availability = new Availability();
        availability.setLawyer(lawyer);
        availability.setStartTime(startTime);
        availability.setEndTime(endTime);
        availability.setAvailable(true);
        
        return availabilityRepository.save(availability);
    }
}