package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.AppointmentRequest;
import org.example.entity.Appointment;
import org.example.entity.Business;
import org.example.repository.BusinessRepository;
import org.example.service.AppointmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final BusinessRepository businessRepository;

    @org.springframework.beans.factory.annotation.Value("${app.admin.secret}")
    private String adminSecret;

    @PostMapping("/businesses")
    public ResponseEntity<?> createBusiness(
            @RequestHeader(value = "X-Admin-Secret", required = false) String secret,
            @RequestBody Business business) {

        if (secret == null || !secret.equals(adminSecret)) {
            return ResponseEntity.status(403).body("Yetkisiz erişim! Sadece sistem yöneticisi işletme oluşturabilir.");
        }
        return ResponseEntity.ok(businessRepository.save(business));
    }

    @GetMapping("/businesses/{slug}/available-slots")
    public ResponseEntity<List<LocalTime>> getAvailableSlots(
            @PathVariable String slug,
            @RequestParam LocalDate date) {
        return ResponseEntity.ok(appointmentService.getAvailableSlots(slug, date));
    }

    @PostMapping("/businesses/{slug}/appointments")
    public ResponseEntity<?> bookAppointment(
            @PathVariable String slug,
            @RequestBody AppointmentRequest request) {
        try {
            Appointment created = appointmentService.bookAppointment(
                    slug,
                    request.getCustomerName(),
                    request.getCustomerPhone(),
                    request.getDate(),
                    request.getTime()
            );
            return ResponseEntity.ok("Randevu başarıyla oluşturuldu! ID: " + created.getId());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @GetMapping("/businesses/{slug}")
    public ResponseEntity<Business> getBusinessInfo(@PathVariable String slug) {
        return businessRepository.findBySlug(slug)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/businesses/{slug}/appointments")
    public ResponseEntity<?> getBusinessAppointments(
            @PathVariable String slug,
            @RequestParam LocalDate date,
            @RequestHeader(value = "X-Panel-Password", required = false) String password) {

        Business business = businessRepository.findBySlug(slug).orElse(null);
        if (business == null) return ResponseEntity.notFound().build();

        if (business.getPanelPassword() != null && !business.getPanelPassword().equals(password)) {
            return ResponseEntity.status(401).body("Hatalı panel şifresi!");
        }

        return ResponseEntity.ok(appointmentService.getAppointmentsForDate(slug, date));
    }

    @DeleteMapping("/appointments/{id}")
    public ResponseEntity<?> cancelAppointment(
            @PathVariable Long id,
            @RequestHeader(value = "X-Panel-Password", required = false) String password) {

        if (password == null || password.isBlank()) {
            return ResponseEntity.status(401).body("Yetkisiz işlem!");
        }
        appointmentService.cancelAppointment(id);
        return ResponseEntity.ok("Randevu iptal edildi.");
    }
}