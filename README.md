
# WhatsApp Entegreli Randevu Sistemi

İşletmeler için geliştirdiğim çoklu işletme (multi-tenant) destekli online randevu ve otomatik hatırlatma uygulaması. 

Her işletme kendi özel linki üzerinden müşteri randevusu alabilir, şifreli yönetim panelinden günlük randevularını takip edebilir. Arka planda çalışan zamanlayıcı servisi, randevusuna 1 gün kalan müşterilere WhatsApp üzerinden otomatik hatırlatma mesajı gönderir.

## Teknolojiler
* **Backend:** Java, Spring Boot, Spring Data JPA
* **Veritabanı:** H2 / PostgreSQL
* **Frontend:** HTML, CSS, JavaScript
* **Entegrasyon:** Docker, WAHA (WhatsApp HTTP API)

## Kurulum
1. Docker üzerinden WAHA servisini başlatıp dashboard ekranından QR kodu okutun:
   `docker run -it --rm -p 3000:3000/tcp -e WAHA_API_KEY=12345 --name waha devlikeapro/waha`
2. `application.properties` dosyasına `app.admin.secret` değerini ekleyin.
3. Projeyi çalıştırın (`localhost:8080`).

## Sayfalar
* **İşletme Kayıt:** `/register.html`
* **Müşteri Randevu:** `/index.html?b={isletme-adi}`
* **Yönetim Paneli:** `/panel.html?b={isletme-adi}`
