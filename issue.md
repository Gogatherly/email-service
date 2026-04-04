# Issue: Implement Email Template Verification Code Dengan Thymeleaf

## Latar Belakang
Service ini sudah memiliki pondasi untuk menerima event email verification dari Kafka, tetapi implementasi pengiriman email masih kosong dan belum ada template HTML yang bisa dipakai ulang. Dibutuhkan template email verification code berbasis Thymeleaf agar email yang dikirim memiliki tampilan yang rapi, konsisten, dan mudah dipelihara.

Dokumen ini ditulis untuk implementasi oleh junior programmer atau AI model yang lebih murah, jadi instruksi dibuat eksplisit dan minim asumsi.

## Tujuan
Membuat fitur email template untuk verification code menggunakan Thymeleaf, lalu menghubungkannya ke flow yang sudah ada di `email-service`.

Hasil akhirnya:
- Service bisa menerima payload verification dari Kafka.
- Service merender template HTML menggunakan Thymeleaf.
- Service mengirim email verification code ke alamat email penerima.

## Kondisi Saat Ini
- Interface email service masih stub: `src/main/java/com/fizu/email_service/service/EmailService.java`
- Implementasi service masih kosong: `src/main/java/com/fizu/email_service/service/EmailServiceImpl.java`
- Kafka listener belum memproses payload: `src/main/java/com/fizu/email_service/listener/EmailListener.java`
- DTO payload sudah ada: `src/main/java/com/fizu/email_service/dto/VerificationMessage.java`
- Konfigurasi mail dan Kafka sudah ada di `src/main/resources/application.yaml`
- Dependency Thymeleaf belum ada di `pom.xml`

## Scope Pekerjaan
Kerjakan hanya fitur verification email template. Jangan sekalian menambah fitur email ticket atau template lain.

## Kebutuhan Fungsional
1. Sistem menerima payload verification email dari Kafka.
2. Payload minimal berisi:
   - `email`
   - `code`
3. Sistem merender email HTML menggunakan Thymeleaf.
4. Email memiliki subject yang jelas, contoh:
   - `Your Verification Code`
   - atau `Kode Verifikasi Akun Anda`
5. Isi email menampilkan verification code secara jelas dan menonjol.
6. Email harus memberi tahu bahwa kode memiliki masa berlaku, tetapi nilai expired time jangan di-hardcode di template jika belum ada requirement final.
7. Email harus memberi tahu user untuk mengabaikan email jika mereka tidak merasa melakukan request.

## Kebutuhan Non-Fungsional
- Gunakan HTML email yang sederhana dan kompatibel untuk client email umum.
- Hindari layout yang terlalu kompleks.
- Gunakan inline-friendly styling atau styling sederhana di dalam template.
- Template harus mudah dipahami dan diubah oleh engineer lain.
- Jangan menyimpan string HTML panjang langsung di Java code.

## Perubahan Teknis Yang Diharapkan

### 1. Tambahkan dependency Thymeleaf
Di `pom.xml`, tambahkan dependency:
- `spring-boot-starter-thymeleaf`

Jika diperlukan untuk mail MIME HTML, gunakan komponen Spring Mail yang sudah tersedia dari starter mail.

### 2. Rapikan contract service
Ubah contract service agar menerima data yang dibutuhkan untuk kirim email verification.

Contoh ekspektasi method:
- `void sendEmailVerification(VerificationMessage message)`

Jangan pertahankan method tanpa parameter karena tidak cukup untuk merender email.

### 3. Implement Kafka listener
`EmailListener` harus:
- didaftarkan sebagai bean Spring bila belum
- menerima payload `VerificationMessage`
- memanggil `EmailService`

Catatan:
- Listener saat ini belum menerima parameter message.
- Pastikan bentuk method listener konsisten dengan Kafka deserializer yang dipakai project.

Jika perlu, tambahkan mapping/deserialisasi JSON payload dengan pendekatan yang paling sederhana dan stabil untuk project ini.

### 4. Implement email sending service
`EmailServiceImpl` minimal harus:
- menggunakan `JavaMailSender`
- menggunakan `SpringTemplateEngine` atau template engine Thymeleaf yang sesuai
- merender template HTML dengan variable context
- mengirim email HTML, bukan plain text

Variable template minimal:
- `code`
- `recipientEmail`

Opsional jika ingin dipakai:
- `appName`
- `supportEmail`
- `expirationMinutes`

### 5. Tambahkan template Thymeleaf
Buat file template baru di lokasi standar Spring Boot, misalnya:
- `src/main/resources/templates/verification-code.html`

Template harus berisi:
- heading/judul email
- penjelasan singkat kenapa user menerima email ini
- blok verification code yang paling menonjol
- catatan keamanan
- fallback text singkat jika user tidak meminta kode tersebut

## Spesifikasi Konten Template
Gunakan struktur konten seperti ini:

### Subject email
Pilih salah satu dan konsisten:
- `Your Verification Code`
- `Kode Verifikasi Akun Anda`

### Konten body yang disarankan
- Sapaan netral
- Penjelasan bahwa email ini berisi kode verifikasi untuk proses login/registrasi/verifikasi akun
- Tampilkan kode dengan ukuran lebih besar dan mudah dibaca
- Informasi bahwa kode bersifat rahasia dan jangan dibagikan
- Informasi untuk mengabaikan email bila request bukan dari user

### Contoh copywriting template
Gunakan isi dengan tone profesional dan singkat. Tidak perlu terlalu marketing.

Contoh struktur teks:
- Judul: `Verification Code`
- Intro: `Use the following code to continue your verification process.`
- Kode utama: `${code}`
- Warning: `Do not share this code with anyone.`
- Footer: `If you did not request this code, you can safely ignore this email.`

Jangan copy persis jika implementer punya versi wording yang lebih cocok, tetapi makna harus tetap sama.

## Desain Template
Desain tidak perlu mewah. Cukup:
- container di tengah
- background netral
- kartu putih atau warna terang
- kode verifikasi ditampilkan dalam box terpisah
- font default yang aman untuk email client
- lebar konten nyaman dibaca di desktop dan mobile

Hindari:
- JavaScript
- asset eksternal yang wajib dimuat
- CSS kompleks yang rawan rusak di email client

## Detail Implementasi Yang Direkomendasikan

### A. Service contract
- `EmailService` menerima `VerificationMessage`

### B. Listener
- Listener menerima payload message dari topic email verification
- Listener hanya bertugas menerima event dan meneruskan ke service

### C. Rendering template
- Buat `Context` Thymeleaf
- Set variable `code`
- Set variable `recipientEmail` bila diperlukan
- Render template `verification-code`

### D. Pengiriman email HTML
- Gunakan `MimeMessage`
- Gunakan helper untuk set:
  - to
  - subject
  - html body

## Acceptance Criteria
- Ada file template Thymeleaf untuk verification code.
- Email service dapat merender template HTML tanpa hardcode HTML panjang di Java.
- Listener verification benar-benar memanggil service dengan payload yang diterima.
- `EmailServiceImpl` benar-benar mengirim email HTML.
- Subject email sudah terdefinisi jelas.
- Verification code tampil dominan di body email.
- Tidak ada implementasi dummy/kosong pada flow verification email utama.

## Definition of Done
- Build project tetap sukses.
- Template tersimpan di folder `resources/templates`.
- Implementasi service dan listener tidak lagi kosong.
- Ada minimal test coverage atau paling tidak test sederhana untuk memastikan template render / service flow utama berjalan.

## Testing Yang Disarankan
Minimal lakukan salah satu atau lebih:
- unit test untuk memastikan Thymeleaf template bisa dirender dengan variable `code`
- unit test untuk `EmailServiceImpl` agar memastikan template diproses dan email HTML dibentuk
- test listener/service sederhana untuk memastikan payload verification diteruskan ke service

Jika test penuh belum memungkinkan, paling tidak pastikan:
- aplikasi berhasil start
- template ditemukan oleh Spring
- email body hasil render mengandung nilai code yang benar

## Catatan Penting
- Jangan menulis HTML email langsung di dalam Java string multi-line jika template file bisa digunakan.
- Jangan memperluas scope ke fitur reset password atau ticket email.
- Jika menemukan kebutuhan baru seperti expiry minutes atau nama aplikasi, tambahkan sebagai variable template yang opsional dan tetap jaga implementasi sederhana.

## Output Yang Diharapkan Dari Implementer
Perubahan minimal kemungkinan menyentuh file berikut:
- `pom.xml`
- `src/main/java/com/fizu/email_service/service/EmailService.java`
- `src/main/java/com/fizu/email_service/service/EmailServiceImpl.java`
- `src/main/java/com/fizu/email_service/listener/EmailListener.java`
- `src/main/resources/templates/verification-code.html`

Opsional:
- konfigurasi tambahan bila diperlukan untuk deserialisasi Kafka message
- test class baru

## Ringkasan Singkat Untuk Engineer
Implement fitur kirim email verification code berbasis Thymeleaf. Listener Kafka menerima `VerificationMessage`, meneruskan ke `EmailService`, service merender `verification-code.html`, lalu mengirim email HTML ke user menggunakan `JavaMailSender`.
