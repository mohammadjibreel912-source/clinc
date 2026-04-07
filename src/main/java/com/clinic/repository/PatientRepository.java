package com.clinic.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.clinic.entity.*;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByFullName(String name);
}