package com.cla.controller;

import com.cla.dto.LawyerRequest;
import com.cla.entity.Availability;
import com.cla.entity.Lawyer;
import com.cla.service.LawyerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/lawyers")
@RequiredArgsConstructor
public class LawyerController {

    private final LawyerService lawyerService;

    @PostMapping
    public ResponseEntity<Lawyer> createLawyer(@Valid @RequestBody LawyerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(lawyerService.createLawyer(request));
    }

    @GetMapping
    public ResponseEntity<List<Lawyer>> getAllLawyers() {
        return ResponseEntity.ok(lawyerService.getAllLawyers());
    }

    @PostMapping("/{lawyerId}/availabilities")
    public ResponseEntity<Availability> addAvailability(
            @PathVariable Long lawyerId,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(lawyerService.addAvailability(lawyerId, startTime, endTime));
    }
}