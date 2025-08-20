package com.cla.service;

import com.cla.dto.LawyerRequest;
import com.cla.entity.Lawyer;
import com.cla.repository.LawyerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LawyerServiceTest {

    @Mock
    private LawyerRepository lawyerRepository;

    @InjectMocks
    private LawyerService lawyerService;

    private LawyerRequest lawyerRequest;
    private Lawyer lawyer;

    @BeforeEach
    void setUp() {
        lawyerRequest = new LawyerRequest();
        lawyerRequest.setName("John Lawyer");
        lawyerRequest.setEmail("john@law.com");
        lawyerRequest.setSpecialization("Criminal Law");

        lawyer = new Lawyer();
        lawyer.setId(1L);
        lawyer.setName("John Lawyer");
        lawyer.setEmail("john@law.com");
        lawyer.setSpecialization("Criminal Law");
    }

    @Test
    void createLawyer_Success() {
        when(lawyerRepository.save(any(Lawyer.class))).thenReturn(lawyer);

        Lawyer result = lawyerService.createLawyer(lawyerRequest);

        assertNotNull(result);
        assertEquals("John Lawyer", result.getName());
        assertEquals("john@law.com", result.getEmail());
        assertEquals("Criminal Law", result.getSpecialization());
        verify(lawyerRepository).save(any(Lawyer.class));
    }

    @Test
    void getAllLawyers_Success() {
        List<Lawyer> lawyers = Arrays.asList(lawyer);
        when(lawyerRepository.findAll()).thenReturn(lawyers);

        List<Lawyer> result = lawyerService.getAllLawyers();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Lawyer", result.get(0).getName());
        verify(lawyerRepository).findAll();
    }
}