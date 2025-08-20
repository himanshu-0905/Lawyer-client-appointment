package com.cla.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Entity
@Data
public class Lawyer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    private String specialization;
    
    @OneToMany(mappedBy = "lawyer", cascade = CascadeType.ALL)
    private List<Availability> availabilities;
    
    @OneToMany(mappedBy = "lawyer", cascade = CascadeType.ALL)
    private List<Appointment> appointments;
}