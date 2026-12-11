package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.entity.Appointment;
import org.example.repository.AppointmentRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReminderScheduler {

    private final AppointmentRepository appointmentRepository;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Scheduled(fixedRate = 30000)
    @Transactional
    public void sendDailyReminders() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        List<Appointment> upcomingAppointments = appointmentRepository
                .findByAppointmentDateAndStatusAndReminderSentFalse(tomorrow, "CONFIRMED");

        if (upcomingAppointments.isEmpty()) {
            return;
        }

        for (Appointment app : upcomingAppointments) {
            String message = String.format(
                    "Merhaba %s, yarın saat %s'te %s randevunuz bulunmaktadır. İptal etmek isterseniz lütfen bilgi veriniz.",
                    app.getCustomerName(),
                    app.getStartTime().toString().substring(0, 5),
                    app.getBusiness().getName()
            );

            boolean sent = sendWhatsAppMessage(app.getCustomerPhone(), message);

            if (sent) {
                app.setReminderSent(true);
                appointmentRepository.save(app);
            }
        }
    }

    private boolean sendWhatsAppMessage(String phone, String text) {
        try {
            String cleanPhone = phone.replaceAll("[^0-9]", "");
            if (cleanPhone.startsWith("0")) {
                cleanPhone = "90" + cleanPhone.substring(1);
            } else if (!cleanPhone.startsWith("90")) {
                cleanPhone = "90" + cleanPhone;
            }
            String chatId = cleanPhone + "@c.us";

            String safeText = text.replace("\"", "\\\"").replace("\n", "\\n");
            String jsonBody = String.format(
                    "{\"session\":\"default\",\"chatId\":\"%s\",\"text\":\"%s\"}",
                    chatId, safeText
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:3000/api/sendText"))
                    .header("Content-Type", "application/json")
                    .header("X-Api-Key", "YOUR_API_KEY")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                log.info("✅ GERÇEK WHATSAPP MESAJI GÖNDERİLDİ -> {}", chatId);
                return true;
            } else {
                log.error("❌ WAHA Hata Döndürdü (Kod: {}): {}", response.statusCode(), response.body());
                return false;
            }
        } catch (Exception e) {
            log.error("❌ WhatsApp servisine ulaşılamadı (WAHA açık mı?): {}", e.getMessage());
            return false;
        }
    }
}