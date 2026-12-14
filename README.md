# CatatFILM - Aplikasi Manajemen Koleksi & Riwayat Menonton (JavaFX MVC)

Aplikasi desktop berbasis JavaFX untuk mengelola koleksi film (`Film Bioskop`, `Film Streaming`, `Film DVD`), data member, serta riwayat menonton dengan penerapan prinsip **Separation of Concerns (SoC)**, arsitektur **Model-View-Controller (MVC)**, dan persistensi data **File I/O** (`.dat` dan `.txt`).

## Arsitektur Paket (MVC)
* `com.mycompany.sistemfilm`: Bootstrapper aplikasi (`Launcher`, `MainFilm`) untuk inisialisasi Model, pemuatan FXML non-statis, dan *Dependency Injection* ke Controller.
* `com.mycompany.sistemfilm.model`: Entitas domain (`Film`, `FilmBioskop`, `FilmStreaming`, `FilmDVD`, `Member`, `ServerSistem`), interface (`DapatDinilai`, `DapatDiunduh`), custom exception (`InvalidFilmException`), layanan log (`TransaksiNonton`), serta repository/File I/O (`CatatFilm`).
* `com.mycompany.sistemfilm.view`: Utilitas dialog UI (`DialogHelper`) serta tampilan deklaratif FXML pada `src/main/resources/fxml/` (`LoginView.fxml`, `DashboardView.fxml`).
* `com.mycompany.sistemfilm.controller`: Pengendali interaksi pengguna, validasi input, dan sinkronisasi View (`LoginController`, `DashboardController`).
* `com.mycompany.sistemfilm.test`: Pengujian unit dan integrasi lapisan Model secara terisolasi (`ModelTest`).

## Prasyarat Sistem
* Java Development Kit (JDK) 21 atau lebih baru
* JavaFX 21 (dikelola otomatis via Apache Maven)
* Apache NetBeans / IDE Java

## Cara Menjalankan Aplikasi & Pengujian
1. Jalankan aplikasi utama melalui Maven atau klik kanan `Launcher.java` -> **Run File**:
   ```bash
   mvn clean javafx:run