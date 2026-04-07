package com.clinic.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Patient {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String fullName;
    private String phoneNumber;
    private LocalDate subscriptionEndDate;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public LocalDate getSubscriptionEndDate() { return subscriptionEndDate; }
 // أضف هذا الـ Constructor يدوياً إذا كنت لا تستخدم Lombok
    public Patient(String fullName) {
        this.fullName = fullName;
    }
    public void setSubscriptionEndDate(LocalDate subscriptionEndDate) { this.subscriptionEndDate = subscriptionEndDate; }
    
    public Patient() {
    }
}