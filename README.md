# PresensiKaryawan

Aplikasi web sistem presensi karyawan berbasis **Java 27 + Spring Boot 4.2 + Thymeleaf** yang dirancang dengan penerapan nyata **Java OOP Polimorfisme** di lapisan domain dan bisnis, serta antarmuka modern (Mode Terang & Mode Gelap, logo dan avatar ilustrasi lokal tanpa ketergantungan CDN eksternal).

---

## Cara Menjalankan Aplikasi

### 1. Mode Default (Database H2 File-Based)
```powershell
.\mvnw.cmd spring-boot:run
```
Buka browser ke `http://localhost:8080`. Data otomatis tersimpan persisten di folder `./data/presensi_db`.

### 2. Mode MySQL (Opsional)
Siapkan database MySQL lokal di port `3306` (`user=root`, password kosong atau sesuaikan di `src/main/resources/application-mysql.properties`), lalu jalankan:
```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

### 3. Menjalankan Unit & Integration Test
```powershell
.\mvnw.cmd test
```

### 4. Deploy ke Fly.io
Konfigurasi siap pakai tersedia di `Dockerfile`, `fly.toml`, dan `src/main/resources/application-prod.properties` (volume persisten `/app/storage` 1 GB untuk H2 database dan upload foto profil).

```powershell
fly auth login
fly launch --copy-config
```
Untuk update deploy berikutnya cukup jalankan `fly deploy` atau push ke branch `main` jika terhubung dengan GitHub.

---

## Akses Awal Sistem
Saat pertama kali dijalankan dengan database kosong, sistem otomatis membuat satu **Kantor Pusat** dan satu akun **Administrator HR** awal:

- **Email:** `admin@presensi.id`
- **Kata Sandi Awal:** `Admin@2026` *(dapat diubah melalui environment variable `APP_ADMIN_PASSWORD` atau langsung melalui menu Profil & Akun setelah masuk)*

Setelah masuk sebagai Administrator HR, Anda dapat:
1. Menambahkan akun karyawan baru (`Karyawan Tetap`, `Karyawan Kontrak`, atau `Karyawan Magang`) melalui menu **Data Karyawan**.
2. Mengatur koordinat dan radius GPS kantor serta membuka layar **Kiosk QR** melalui menu **Pengaturan**.

---

## Arsitektur 4 Pilar Java OOP Polimorfisme

1. **Inheritance & Override pada Jenis Karyawan (`abstract class Karyawan`):**
   - `KaryawanTetap`, `KaryawanKontrak`, dan `KaryawanMagang` mengimplementasikan perilaku berbeda untuk `hitungTunjanganKehadiran()`, `hitungPotonganTerlambat()`, `bolehWfh()`, dan `getKuotaCutiTahunan()`.
2. **Strategy Pattern pada Metode Presensi (`interface MetodePresensi`):**
   - `PresensiGpsGeofence` (perhitungan jarak Haversine), `PresensiQrDinamis` (token berotasi 60 detik + gambar QR ZXing), `PresensiWfh`, dan `PresensiKoreksiAdmin`.
3. **Strategy Pattern pada Aturan Shift (`interface AturanShift`):**
   - `ShiftReguler`, `ShiftMalam` (lintas tengah malam), dan `ShiftFleksibel`.
4. **Strategy Pattern pada Export Laporan (`interface ReportExporter`):**
   - `PdfReportExporter` (OpenPDF), `ExcelReportExporter` (Apache POI `.xlsx`), dan `CsvReportExporter` (UTF-8 BOM).

```mermaid
classDiagram
    class Karyawan {
        <<abstract>>
        #String nip
        #String nama
        #TipeShift tipeShift
        +hitungTunjanganKehadiran(int)* long
        +hitungPotonganTerlambat(int)* long
        +bolehWfh()* boolean
        +getKuotaCutiTahunan()* int
    }
    class KaryawanTetap {
        +hitungTunjanganKehadiran(int) long
        +hitungPotonganTerlambat(int) long
        +bolehWfh() boolean
        +getKuotaCutiTahunan() int
    }
    class KaryawanKontrak {
        +hitungTunjanganKehadiran(int) long
        +hitungPotonganTerlambat(int) long
        +bolehWfh() boolean
        +getKuotaCutiTahunan() int
    }
    class KaryawanMagang {
        +hitungTunjanganKehadiran(int) long
        +hitungPotonganTerlambat(int) long
        +bolehWfh() boolean
        +getKuotaCutiTahunan() int
    }
    Karyawan <|-- KaryawanTetap
    Karyawan <|-- KaryawanKontrak
    Karyawan <|-- KaryawanMagang

    class MetodePresensi {
        <<interface>>
        +verifikasi(PermintaanPresensi, Karyawan, PengaturanKantor) HasilVerifikasi
    }
    class PresensiGpsGeofence
    class PresensiQrDinamis
    class PresensiWfh
    class PresensiKoreksiAdmin
    MetodePresensi <|.. PresensiGpsGeofence
    MetodePresensi <|.. PresensiQrDinamis
    MetodePresensi <|.. PresensiWfh
    MetodePresensi <|.. PresensiKoreksiAdmin

    class AturanShift {
        <<interface>>
        +evaluasiCheckIn(LocalDateTime) HasilEvaluasiMasuk
        +hitungMenitLembur(LocalDateTime, LocalDateTime) int
    }
    class ShiftReguler
    class ShiftMalam
    class ShiftFleksibel
    AturanShift <|.. ShiftReguler
    AturanShift <|.. ShiftMalam
    AturanShift <|.. ShiftFleksibel

    class ReportExporter {
        <<interface>>
        +export(String, List~BarisRekapKaryawan~) byte[]
    }
    class PdfReportExporter
    class ExcelReportExporter
    class CsvReportExporter
    ReportExporter <|.. PdfReportExporter
    ReportExporter <|.. ExcelReportExporter
    ReportExporter <|.. CsvReportExporter
```
