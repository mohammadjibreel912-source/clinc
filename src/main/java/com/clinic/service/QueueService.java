package com.clinic.service;

import com.clinic.entity.Appointment;
import com.clinic.entity.*;
import com.clinic.repository.AppointmentRepository;
import com.clinic.constant.AppointmentStatus; // تأكد من الـ Import الصح
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class QueueService {

    @Autowired
    private AppointmentRepository appointmentRepo;

    public Appointment registerAppointment(Patient patient, int serviceDuration) {
        LocalDateTime nextAvailableTime;
        Optional<Appointment> lastAppt = appointmentRepo.findTopByOrderByStartTimeDesc();

        if (lastAppt.isPresent()) {
            Appointment last = lastAppt.get();
            // حساب الوقت بشكل صريح لحل مشكلة الـ Inference
            nextAvailableTime = last.getStartTime().plusMinutes(last.getDurationMinutes() + last.getExtraMinutes());
        } else {
            nextAvailableTime = LocalDateTime.now();
        }

        Appointment appt = new Appointment();
        appt.setPatient(patient);
        appt.setStartTime(nextAvailableTime);
        appt.setDurationMinutes(serviceDuration);
        appt.setStatus(AppointmentStatus.WAITING); // تعيين الحالة الافتراضية
        return appointmentRepo.save(appt);
    }

    @Transactional
    public void addExtraTime(Long appointmentId, int extraMins) {
        Appointment current = appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
        
        current.setExtraMinutes(current.getExtraMinutes() + extraMins);
        
        // زحزحة المواعيد القادمة التي في حالة WAITING
        List<Appointment> upcoming = appointmentRepo.findAllByStatusOrderByStartTimeAsc(AppointmentStatus.WAITING);
        for (Appointment next : upcoming) {
            if (next.getStartTime().isAfter(current.getStartTime())) {
                next.setStartTime(next.getStartTime().plusMinutes(extraMins));
            }
        }
        appointmentRepo.saveAll(upcoming);
    }
}