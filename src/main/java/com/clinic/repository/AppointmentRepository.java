package com.clinic.repository;

import com.clinic.constant.AppointmentStatus;
import com.clinic.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    // 1. الميثود الأساسية لجلب الدور (مرتبة حسب وقت البدء)
    List<Appointment> findAllByStatusOrderByStartTimeAsc(AppointmentStatus status);

    // 2. الميثود المسؤولة عن تشفيت المواعيد (تستخدم الـ Enum والترتيب)
    List<Appointment> findAllByStatusAndStartTimeAfterOrderByStartTimeAsc(AppointmentStatus status, LocalDateTime startTime);

    // 3. لجلب آخر موعد تم تسجيله (عشان نعرف الموعد الجديد متى يبدأ)
    Optional<Appointment> findTopByOrderByStartTimeDesc();

    // 4. لجلب آخر موعد "منتظر" فقط
    Optional<Appointment> findTopByStatusOrderByStartTimeDesc(AppointmentStatus status);

    // ملاحظة: حذفنا الميثود اللي كانت تستقبل String لأن السيستم عندك شغال Enum
}