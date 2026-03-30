# Email Service

`email-service` adalah backend service untuk mengirim email verifikasi akun pada ekosistem Gogatherly. Service ini mengonsumsi event dari Kafka, memvalidasi payload JSON, merender template email HTML dengan Thymeleaf, lalu mengirim email melalui SMTP.

## Fitur Utama

- Consume message verifikasi dari Kafka topic `email-verification`
- Validasi payload email dan kode verifikasi dengan Jakarta Validation
- Render email HTML menggunakan template Thymeleaf
- Kirim email melalui `JavaMailSender`
- Mendukung konfigurasi runtime lewat environment variable dan file `.env`

## Tech Stack

- Java 25
- Spring Boot 4
- Spring Kafka
- Spring Mail
- Thymeleaf
- Maven

## Alur Service

1. Producer mengirim payload JSON ke Kafka topic email verification.
2. `EmailListener` membaca payload dari topic yang dikonfigurasi.
3. Payload di-deserialize ke `VerificationMessage`.
4. Listener memvalidasi field `email` dan `code`.
5. `EmailServiceImpl` merender template `verification-code.html`.
6. Service mengirim email HTML ke alamat tujuan lewat SMTP.

## Struktur Penting

- `src/main/java/com/fizu/email_service/listener/EmailListener.java`
  Listener Kafka untuk event email verification.
- `src/main/java/com/fizu/email_service/service/EmailServiceImpl.java`
  Implementasi pengiriman email HTML.
- `src/main/java/com/fizu/email_service/dto/VerificationMessage.java`
  DTO payload verifikasi.
- `src/main/resources/templates/verification-code.html`
  Template email verifikasi.
- `src/main/resources/application.yaml`
  Konfigurasi Kafka, mail, dan properti aplikasi.

## Format Payload

Payload yang dikonsumsi dari Kafka berupa JSON:

```json
{
  "email": "user@example.com",
  "code": "123456"
}
```

Aturan validasi:

- `email` wajib diisi dan harus berformat email yang valid
- `code` wajib diisi

## Konfigurasi Environment

Service membaca environment variable langsung dari sistem, dan saat startup juga mencoba memuat file `.env` ke system properties.

Variabel yang digunakan:

| Variable | Default | Keterangan |
| --- | --- | --- |
| `EMAIL_USERNAME` | - | Username SMTP |
| `EMAIL_PASSWORD` | - | Password atau app password SMTP |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Alamat broker Kafka |
| `KAFKA_TOPIC_EMAIL_VERIFICATION` | `email-verification` | Topic untuk email verification |
| `KAFKA_GROUP_EMAIL_VERIFICATION` | `email-verification-group` | Consumer group verification |
| `KAFKA_TOPIC_EMAIL_TICKET` | `email-ticket` | Topic email ticket, sudah disiapkan di config |
| `KAFKA_GROUP_EMAIL_TICKET` | `email-ticket-group` | Consumer group email ticket |
| `APP_MAIL_FROM` | `${spring.mail.username}` | Alamat pengirim email |
| `APP_MAIL_APP_NAME` | `Gogatherly` | Nama aplikasi pada template email |
| `APP_MAIL_SUPPORT_EMAIL` | `${spring.mail.username}` | Email support yang tampil di template |
| `APP_MAIL_EXPIRATION_MINUTES` | `10` | Masa berlaku kode verifikasi |
| `APP_MAIL_SUBJECT_VERIFICATION` | `Your Verification Code` | Subject email verifikasi |
| `APP_MAIL_TEMPLATE_VERIFICATION` | `verification-code` | Nama template Thymeleaf |

Contoh `.env` minimal:

```env
EMAIL_USERNAME=your-smtp-account@gmail.com
EMAIL_PASSWORD=your-app-password
KAFKA_BOOTSTRAP_SERVERS=localhost:9092
KAFKA_TOPIC_EMAIL_VERIFICATION=email-verification
KAFKA_GROUP_EMAIL_VERIFICATION=email-verification-group
APP_MAIL_FROM=noreply@gogatherly.dev
APP_MAIL_APP_NAME=Gogatherly
APP_MAIL_SUPPORT_EMAIL=support@gogatherly.dev
APP_MAIL_EXPIRATION_MINUTES=10
APP_MAIL_SUBJECT_VERIFICATION=Your Verification Code
```

## Menjalankan Service

Pastikan Java 25 dan broker Kafka tersedia.

```bash
./mvnw spring-boot:run
```

Atau build lalu jalankan JAR:

```bash
./mvnw clean package
java -jar target/email-service-0.0.1-SNAPSHOT.jar
```

## Menjalankan Test

```bash
./mvnw test
```

## Catatan Implementasi

- Konfigurasi SMTP default diarahkan ke Gmail SMTP SSL pada port `465`
- Listener verification berjalan dengan `concurrency = 4`
- Template email memakai variabel `code`, `recipientEmail`, `appName`, `supportEmail`, dan `expirationMinutes`
- Konfigurasi topic `email-ticket` sudah ada di `application.yaml`, tetapi flow pengirimannya belum diimplementasikan di service ini

## Status Repository

Repository remote yang terpasang:

- `origin`: `https://github.com/AFisFisabilillah/email-service.git`

README ini mendokumentasikan implementasi service saat ini pada branch aktif repository.
