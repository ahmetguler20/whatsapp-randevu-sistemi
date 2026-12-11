package org.example.repository;

import org.example.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {


    List<Appointment> findByBusinessIdAndAppointmentDateAndStatusNot(
            Long businessId, LocalDate appointmentDate, String status);


    boolean existsByBusinessIdAndAppointmentDateAndStartTimeAndStatusNot(
            Long businessId, LocalDate appointmentDate, LocalTime startTime, String status);

    List<Appointment> findByAppointmentDateAndStatusAndReminderSentFalse(
            LocalDate appointmentDate, String status);
}