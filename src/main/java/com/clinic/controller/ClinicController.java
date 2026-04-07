package com.clinic.controller;

import com.clinic.service.ClinicService;
import com.clinic.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/clinic")
public class ClinicController {

    @Autowired private ClinicService clinicService;
    @Autowired private PatientRepository patientRepository;

    @GetMapping("/book")
    public String showBookingPage(Model model) {
        model.addAttribute("allPatients", patientRepository.findAll()); 
        return "patient-booking";
    }

    @PostMapping("/add")
    public String addPatient(@RequestParam(required = false) String existingPatientName,
                             @RequestParam(required = false) String firstName, 
                             @RequestParam(required = false) String lastName,
                             @RequestParam(defaultValue = "false") boolean nutrition,
                             @RequestParam(defaultValue = "false") boolean cosmetic) {
        
        // 1. تحديد الاسم النهائي
        String finalName;
        if (existingPatientName != null && !existingPatientName.isEmpty()) {
            finalName = existingPatientName;
        } else {
            finalName = (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
        }
        
        // 2. بناء معلومات الخدمات كـ String ليظهر في القائمة (كما كنت تفعل سابقاً)
        List<String> selectedServices = new ArrayList<>();
        if (nutrition) selectedServices.add("تغذية");
        if (cosmetic) selectedServices.add("تجميل");
        
        String serviceInfo = selectedServices.isEmpty() ? "" : " [" + String.join(" + ", selectedServices) + "]";

        // 3. المناداة الصحيحة للميثود (String, boolean, boolean) كما هي معرفة في الـ Service
        clinicService.addAppointment(finalName.trim() + serviceInfo, nutrition, cosmetic);
        
        return "redirect:/clinic/waiting-room";
    }

    @GetMapping("/doctor")
    public String showDoctorPage(Model model) {
        model.addAttribute("queue", clinicService.getWaitingQueue());
        return "doctor";
    }

    @GetMapping("/waiting-room")
    public String showWaitingRoom(Model model) {
        model.addAttribute("queue", clinicService.getWaitingQueue());
        return "waiting-room";
    }

    @GetMapping("/api/queue")
    @ResponseBody
    public List<Map<String, Object>> getQueueApi() {
        return clinicService.getWaitingQueue().stream().map(appt -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", appt.getId());
            map.put("patientName", appt.getPatient().getFullName());
            map.put("startTime", appt.getStartTime().toString());
            map.put("extra", appt.getExtraMinutes());
            return map;
        }).collect(Collectors.toList());
    }

    @PostMapping("/extra")
    public String addExtra(@RequestParam Long id, @RequestParam int mins) {
        clinicService.addExtraTime(id, mins);
        return "redirect:/clinic/doctor";
    }

    @PostMapping("/skip")
    public String skip(@RequestParam Long id) {
        clinicService.skipPatient(id);
        return "redirect:/clinic/doctor";
    }

    @PostMapping("/complete")
    public String complete(@RequestParam Long id) {
        clinicService.completeAppointment(id);
        return "redirect:/clinic/doctor";
    }
    
  
}