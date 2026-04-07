package com.clinic.service;

import com.clinic.entity.Appointment;
import com.clinic.entity.Patient;
import com.clinic.repository.AppointmentRepository;
import com.clinic.repository.PatientRepository;
import com.clinic.constant.AppointmentStatus; // تأكد من استيراد الـ Enum صح
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ClinicService {

    @Autowired private AppointmentRepository apptRepo;
    @Autowired private PatientRepository patientRepo;

    public List<Appointment> getWaitingQueue() {
        // الحل: مرر الـ Enum وليس الـ String "WAITING"
        return apptRepo.findAllByStatusOrderByStartTimeAsc(AppointmentStatus.WAITING);
    }

    @Transactional
    public void addAppointment(String name, boolean nutrition, boolean cosmetic) {
        Patient patient = patientRepo.findByFullName(name)
                .orElseGet(() -> {
                    Patient p = new Patient();
                    p.setFullName(name);
                    return patientRepo.save(p);
                });

        List<Appointment> activeQueue = getWaitingQueue();
        LocalDateTime nextStart = activeQueue.isEmpty() ? LocalDateTime.now() : 
            activeQueue.get(activeQueue.size() - 1).getStartTime().plusMinutes(10);

        Appointment appt = new Appointment();
        appt.setPatient(patient);
        appt.setStartTime(nextStart);
        appt.setNutrition(nutrition);
        appt.setCosmetic(cosmetic);
        appt.setStatus(AppointmentStatus.WAITING); // الحل هنا
        appt.setExtraMinutes(0);
        apptRepo.save(appt);
    }

    @Transactional
    public void addExtraTime(Long id, int mins) {
        Appointment current = apptRepo.findById(id).orElseThrow();
        current.setExtraMinutes(current.getExtraMinutes() + mins);
        apptRepo.save(current);

        List<Appointment> upcoming = getWaitingQueue();
        for (Appointment next : upcoming) {
            if (next.getStartTime().isAfter(current.getStartTime())) {
                next.setStartTime(next.getStartTime().plusMinutes(mins));
                apptRepo.save(next);
            }
        }
    }

    @Transactional
    public void completeAppointment(Long id) {
        apptRepo.findById(id).ifPresent(completedAppt -> {
            // 1. إنهاء الموعد الحالي
            completedAppt.setStatus(AppointmentStatus.COMPLETED);
            apptRepo.save(completedAppt);

            // 2. جلب المواعيد المنتظرة المتبقية بالترتيب
            List<Appointment> remainingQueue = apptRepo.findAllByStatusOrderByStartTimeAsc(AppointmentStatus.WAITING);

            if (!remainingQueue.isEmpty()) {
                // أول شخص في قائمة الانتظار لازم يبدأ "الآن"
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime nextExpectedStart = now;

                for (Appointment next : remainingQueue) {
                    next.setStartTime(nextExpectedStart);
                    apptRepo.save(next);
                    
                    // المريض اللي بعده بيبدأ بعد 10 دقائق من الموعد الجديد
                    nextExpectedStart = nextExpectedStart.plusMinutes(10 + next.getExtraMinutes());
                }
            }
        });
    }

    @Transactional
    public void skipPatient(Long id) {
        apptRepo.findById(id).ifPresent(appt -> {
            List<Appointment> queue = getWaitingQueue();
            if (queue.size() > 1) {
                Appointment last = queue.get(queue.size() - 1);
                appt.setStartTime(last.getStartTime().plusMinutes(10));
                apptRepo.save(appt);
            }
        });
    }
    
    
}