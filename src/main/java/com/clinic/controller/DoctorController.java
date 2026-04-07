package com.clinic.controller;

import com.clinic.entity.*;
import com.clinic.repository.PatientRepository;
import com.clinic.service.QueueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/doctor")
public class DoctorController {

    @Autowired private QueueService queueService;
    @Autowired private PatientRepository patientRepo;

    // تجديد اشتراك (4 أسابيع)
    @PostMapping("/renew/{patientId}")
    public void renewSubscription(@PathVariable Long patientId) {
        Patient p = patientRepo.findById(patientId).orElseThrow();
        p.setSubscriptionEndDate(LocalDate.now().plusDays(28)); // 4 أسابيع
        patientRepo.save(p);
    }

    // زيادة وقت للجلسة الحالية
    @PatchMapping("/add-time/{apptId}")
    public void addExtraTime(@PathVariable Long apptId, @RequestParam int mins) {
        queueService.addExtraTime(apptId, mins);
    }
}