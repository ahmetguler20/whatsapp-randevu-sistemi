package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Appointment;
import org.example.entity.Business;
import org.example.repository.AppointmentRepository;
import org.example.repository.BusinessRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final BusinessRepository businessRepository;
    private final AppointmentRepository appointmentRepository;

    public List<LocalTime> getAvailableSlots(String slug, LocalDate date) {
        LocalDate today = LocalDate.now();
        if (date.isBefore(today)) {
            return List.of();
        }

        Business business = businessRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("İşletme bulunamadı!"));

        List<Appointment> existingAppointments = appointmentRepository
                .findByBusinessIdAndAppointmentDateAndStatusNot(business.getId(), date, "CANCELLED");

        Set<LocalTime> bookedTimes = existingAppointments.stream()
                .map(Appointment::getStartTime)
                .collect(Collectors.toSet());

        List<LocalTime> availableSlots = new ArrayList<>();
        LocalTime current = business.getWorkStartTime();
        LocalTime now = LocalTime.now();

        while (current.plusMinutes(business.getSlotDurationMinutes()).compareTo(business.getWorkEndTime()) <= 0) {
            boolean isPastToday = date.isEqual(today) && !current.isAfter(now);

            if (!bookedTimes.contains(current) && !isPastToday) {
                availableSlots.add(current);
            }
            current = current.plusMinutes(business.getSlotDurationMinutes());
        }

        return availableSlots;
    }

    public Appointment bookAppointment(String slug, String customerName, String customerPhone, LocalDate date, LocalTime time) {
        LocalDate today = LocalDate.now();
        if (date.isBefore(today) || (date.isEqual(today) && !time.isAfter(LocalTime.now()))) {
            throw new RuntimeException("Geçmiş bir tarih veya saate randevu alınamaz!");
        }
        Business business = businessRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("İşletme bulunamadı!"));

        boolean isTaken = appointmentRepository.existsByBusinessIdAndAppointmentDateAndStartTimeAndStatusNot(
                business.getId(), date, time, "CANCELLED");

        if (isTaken) {
            throw new RuntimeException("Seçtiğiniz saat maalesef az önce doldu!");
        }

        Appointment appointment = new Appointment();
        appointment.setBusiness(business);
        appointment.setCustomerName(customerName);
        appointment.setCustomerPhone(customerPhone);
        appointment.setAppointmentDate(date);
        appointment.setStartTime(time);
        appointment.setStatus("CONFIRMED");

        return appointmentRepository.save(appointment);
    }
    public List<Appointment> getAppointmentsForDate(String slug, LocalDate date) {
        Business business = businessRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("İşletme bulunamadı!"));

        return appointmentRepository.findByBusinessIdAndAppointmentDateAndStatusNot(
                business.getId(), date, "CANCELLED");
    }

    public void cancelAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Randevu bulunamadı!"));
        appointment.setStatus("CANCELLED");
        appointmentRepository.save(appointment);
    }
}