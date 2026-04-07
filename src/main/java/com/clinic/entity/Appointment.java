package com.clinic.entity;

import com.clinic.constant.AppointmentStatus;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Appointment {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER) // عشان يظهر الاسم فوراً في الـ Waiting room
    @JoinColumn(name = "patient_id")
    private Patient patient;
    private LocalDateTime startTime;
    private int durationMinutes;
    private int extraMinutes = 0;

    private boolean nutrition;
    private boolean cosmetic;
    @Enumerated(EnumType.STRING)
    private AppointmentStatus status = AppointmentStatus.WAITING;

    // Getters and Setters (إلزامية بدلاً من Lombok)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public int getExtraMinutes() { return extraMinutes; }
    public void setExtraMinutes(int extraMinutes) { this.extraMinutes = extraMinutes; }

    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }
    
 // في ملف Appointment.java
    public boolean isNutrition() {
        return nutrition;
    }

    public void setNutrition(boolean nutrition) {
        this.nutrition = nutrition;
    }

    public boolean isCosmetic() {
        return cosmetic;
    }

    public void setCosmetic(boolean cosmetic) {
        this.cosmetic = cosmetic;
    }
}