# Tutorial Menjalankan Email Service

Dokumen ini menjelaskan dua cara menjalankan `email-service`: dengan Maven untuk local development, atau dengan Docker untuk menjalankan service dalam container.

## Prasyarat

Sebelum mulai, pastikan:

- Broker Kafka sudah berjalan dan topic yang dibutuhkan tersedia
- Kredensial SMTP valid sudah disiapkan
- File `.env` di root project berisi konfigurasi yang dibutuhkan

Contoh `.env`:

```env
EMAIL_USERNAME=your-smtp-account@gmail.com
EMAIL_PASSWORD=your-app-password
KAFKA_BOOTSTRAP_SERVERS=localhost:9092
KAFKA_TOPIC_EMAIL_VERIFICATION=email-verification
KAFKA_GROUP_EMAIL_VERIFICATION=email-verification-group
KAFKA_TOPIC_EMAIL_TICKET=email-ticket
KAFKA_GROUP_EMAIL_TICKET=email-ticket-group
APP_MAIL_FROM=noreply@gogatherly.dev
APP_MAIL_APP_NAME=Gogatherly
APP_MAIL_SUPPORT_EMAIL=support@gogatherly.dev
APP_MAIL_EXPIRATION_MINUTES=10
APP_MAIL_SUBJECT_VERIFICATION=Your Verification Code
APP_MAIL_TEMPLATE_VERIFICATION=verification-code
```

## Menjalankan Dengan Maven

### 1. Siapkan Java

Project ini menggunakan Java 25. Cek versi Java:

```bash
java -version
```

### 2. Jalankan service

Gunakan Maven Wrapper dari root project:

```bash
./mvnw spring-boot:run
```

Cara ini cocok untuk development karena perubahan kode bisa langsung dibuild ulang dengan tooling Maven/Spring Boot.

### 3. Atau build JAR lalu jalankan

```bash
./mvnw clean package
java -jar target/email-service-0.0.1-SNAPSHOT.jar
```

Cara ini cocok jika ingin memastikan artifact hasil build berjalan seperti mode deployment standar.

## Menjalankan Dengan Docker

### 1. Build image

```bash
docker build -t gogatherly/email-service .
```

Image akan dibuild memakai multi-stage build dari `Dockerfile` yang ada di repository.

### 2. Jalankan container

Jika semua environment variable sudah ada di `.env`, jalankan:

```bash
docker run --rm --name email-service --env-file .env gogatherly/email-service
```

### 3. Jika Kafka berjalan di host machine

`localhost:9092` di dalam container akan menunjuk ke container itu sendiri, bukan ke host. Untuk kasus ini, pakai alamat broker yang dapat diakses dari container.

Contoh di Linux:

```bash
docker run --rm \
  --name email-service \
  --add-host=host.docker.internal:host-gateway \
  --env-file .env \
  -e KAFKA_BOOTSTRAP_SERVERS=host.docker.internal:9092 \
  gogatherly/email-service
```

Jika Kafka berjalan di container lain atau server terpisah, ganti `KAFKA_BOOTSTRAP_SERVERS` dengan hostname atau IP broker tersebut.

## Verifikasi Dasar

Setelah service berjalan:

- Pastikan tidak ada error koneksi SMTP saat startup
- Pastikan consumer berhasil terkoneksi ke Kafka broker
- Kirim payload JSON ke topic `email-verification`

Contoh payload:

```json
{
  "email": "user@example.com",
  "code": "123456"
}
```

## Menjalankan Test

```bash
./mvnw test
```

## Ringkasan Pilihan

- Gunakan Maven jika fokus pada development lokal dan debugging
- Gunakan Docker jika ingin environment yang lebih konsisten atau akan dijalankan sebagai container
