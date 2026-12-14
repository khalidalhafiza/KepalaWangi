# ProjectKepalaWangi — Sistem Kasir & Layanan Cuci Helm (JavaFX MVC)

Aplikasi desktop berbasis JavaFX untuk mengelola transaksi cuci helm (`Standar`, `Premium`, `Express`), data pelanggan, serta pencatatan transaksi dengan penerapan **Separation of Concerns (SoC)**, arsitektur **Model-View-Controller (MVC)**, dan persistensi **File I/O** (`.dat` dan `.txt`).

## Arsitektur Paket (MVC)
- `com.mycompany.projectkepalawangi`: Bootstrapper aplikasi (`Launcher`, `ProjectKepalaWangi`) untuk memuat FXML via `FXMLLoader` dan menyuntikkan dependensi ke Controller.
- `com.mycompany.projectkepalawangi.model`: Entitas domain (`LayananCuci`, `CuciStandar`, `CuciPremium`, `CuciExpress`, `Pelanggan`, `RuangTunggu`), interface (`CetakNota`, `BisaGaransi`), exception (`DataTidakDitemukanException`), transaksi (`TransaksiCuci`), dan repository/File I/O (`OutletKepalaWangi`).
- `com.mycompany.projectkepalawangi.view`: Utilitas dialog (`DialogHelper`) serta tampilan deklaratif FXML pada `src/main/resources/fxml/` (`LoginView.fxml`, `DashboardView.fxml`).
- `com.mycompany.projectkepalawangi.controller`: Pengendali interaksi pengguna, validasi form, dan pembaruan tampilan (`LoginController`, `DashboardController`).
- `com.mycompany.projectkepalawangi.test`: Pengujian unit dan integrasi lapisan Model (`ModelTest`).

## Prasyarat Sistem
- Java Development Kit (JDK) 21 atau sesuai konfigurasi `pom.xml`
- JavaFX 21 (dikelola melalui Maven)
- Apache Maven / IDE (Apache NetBeans, IntelliJ IDEA, atau VS Code)

## Cara Menjalankan Aplikasi & Pengujian
1. Jalankan aplikasi utama melalui `Launcher.java` atau perintah Maven:
   `mvn clean javafx:run`
2. Jalankan pengujian lapisan Model (`ModelTest.java`) dengan mengaktifkan VM option `-ea`:
   `java -ea ... com.mycompany.projectkepalawangi.test.ModelTest`