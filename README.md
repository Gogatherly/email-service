# Email Service

`email-service` adalah backend service Gogatherly untuk mengonsumsi event verifikasi dari Kafka, memvalidasi payload JSON, merender template email HTML dengan Thymeleaf, lalu mengirim email melalui SMTP.

## Fitur Utama

- Consume message verifikasi dari topic Kafka `email-verification`
- Validasi payload menggunakan Jakarta Validation
- Render email HTML dengan Thymeleaf
- Kirim email via `JavaMailSender`
- Mendukung konfigurasi dari environment variable atau file `.env`

## Tech Stack

- Java 25
- Spring Boot 4
- Spring Kafka
- Spring Mail
- Thymeleaf
- Maven
- Docker

## Alur Service

1. Producer mengirim payload JSON ke topic email verification.
2. `EmailListener` membaca payload dari topic yang dikonfigurasi.
3. Payload di-deserialize ke `VerificationMessage`.
4. Listener memvalidasi field `email` dan `code`.
5. `EmailServiceImpl` merender template `verification-code.html`.
6. Service mengirim email HTML ke alamat tujuan lewat SMTP.

## Format Payload

Payload yang dikonsumsi:

```json
{
  "email": "user@example.com",
  "code": "123456"
}
```

Aturan validasi:

- `email` wajib diisi dan harus valid
- `code` wajib diisi

## Konfigurasi Environment

Service membaca environment variable langsung dari sistem. Saat startup, service juga mencoba memuat file `.env` dari root project.

| Variable | Default | Keterangan |
| --- | --- | --- |
| `EMAIL_USERNAME` | - | Username SMTP |
| `EMAIL_PASSWORD` | - | Password atau app password SMTP |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Alamat broker Kafka |
| `KAFKA_TOPIC_EMAIL_VERIFICATION` | `email-verification` | Topic email verification |
| `KAFKA_GROUP_EMAIL_VERIFICATION` | `email-verification-group` | Consumer group verification |
| `KAFKA_TOPIC_EMAIL_TICKET` | `email-ticket` | Topic email ticket |
| `KAFKA_GROUP_EMAIL_TICKET` | `email-ticket-group` | Consumer group email ticket |
| `APP_MAIL_FROM` | `${spring.mail.username}` | Alamat pengirim email |
| `APP_MAIL_APP_NAME` | `Gogatherly` | Nama aplikasi pada template |
| `APP_MAIL_SUPPORT_EMAIL` | `${spring.mail.username}` | Email support pada template |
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

## Cara Menjalankan

Project ini bisa dijalankan dengan Maven atau Docker. Panduan lengkap ada di [TUTORIAL.md](./TUTORIAL.md).

### Opsi 1: Maven

Pastikan Java 25 tersedia, lalu jalankan:

```bash
./mvnw spring-boot:run
```

Atau build JAR lebih dulu:

```bash
./mvnw clean package
java -jar target/email-service-0.0.1-SNAPSHOT.jar
```

### Opsi 2: Docker

Build image:

```bash
docker build -t gogatherly/email-service .
```

Jalankan container dengan file `.env`:

```bash
docker run --rm --name email-service --env-file .env gogatherly/email-service
```

Jika Kafka berjalan di host machine, jangan gunakan `localhost:9092` dari dalam container. Ganti `KAFKA_BOOTSTRAP_SERVERS` ke alamat broker yang bisa diakses container, misalnya `host.docker.internal:9092` atau hostname/IP broker yang memang dipublikasikan ke jaringan container.

## Menjalankan Test

```bash
./mvnw test
```

## Catatan Implementasi

- Default SMTP diarahkan ke Gmail SMTP SSL port `465`
- Konfigurasi topic `email-ticket` sudah ada, tetapi flow pengirimannya belum diimplementasikan
- Template email menggunakan variabel `code`, `recipientEmail`, `appName`, `supportEmail`, dan `expirationMinutes`

## Repository

- Remote `origin`: `https://github.com/AFisFisabilillah/email-service.git`
