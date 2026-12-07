package com.mycompany.projectkepalawangi;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class ProjectKepalaWangi extends Application {

    private OutletKepalaWangi outletPusat;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarTransaksi;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        outletPusat = new OutletKepalaWangi("Kepala Wangi Outlet Utama");
        outletPusat.bukaOutlet();
        outletPusat.muatDataDariFile();

        if (outletPusat.getJumlahTransaksi() == 0) {
            try {
                outletPusat.tambahTransaksi(new CuciStandar(101, "Iman", "Full Face", "Vanilla"));
                outletPusat.tambahTransaksi(new CuciPremium(102, "Garaa", "Ceramic", 2));
                outletPusat.tambahTransaksi(new CuciExpress(103, "Mesi", 15, true));
                outletPusat.tambahPelanggan(new Pelanggan("P001", "El Iman"));
                outletPusat.tambahPelanggan(new Pelanggan("P002", "Garaa Ga"));
            } catch (Exception e) {
                System.out.println("Error inisialisasi: " + e.getMessage());
            }
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("Kepala Wangi - Login Kasir");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            outletPusat.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("CUCI HELM KEPALA WANGI");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        Label lblSubjudul = new Label("Silakan login menggunakan akun kasir (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Kasir: " + user);
                perbaruiTampilanTransaksi();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("Kepala Wangi - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(840);
                primaryStage.setMinHeight(560);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        });

        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"));
        
        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 300);
        
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblAppTitle = new Label("KEPALA WANGI DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Kasir: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #e9eef5; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        lblStatistik = new Label();
        lblStatistik.setWrapText(true);
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar transaksi untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Transaksi Cuci Helm Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        GridPane gridTransaksi = new GridPane();
        gridTransaksi.setHgap(10);
        gridTransaksi.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Cuci Standar", "Cuci Premium", "Cuci Express");
        cbJenis.setValue("Cuci Standar");
        cbJenis.setPrefWidth(230);

        TextField tfId = new TextField();
        tfId.setPromptText("Contoh: 104");
        tfId.setPrefWidth(230);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Nama pelanggan...");
        tfNama.setPrefWidth(230);

        Label lblKhusus1 = new Label("Jenis Helm:");
        TextField tfKhusus1 = new TextField();
        tfKhusus1.setPromptText("Full Face / Half Face");

        Label lblKhusus2 = new Label("Aroma Parfum:");
        TextField tfKhusus2 = new TextField();
        tfKhusus2.setPromptText("Vanilla / Kopi / Lemon");

        Button btnTambah = new Button("Tambah Transaksi");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridTransaksi.add(new Label("Jenis Layanan:"), 0, 0);
        gridTransaksi.add(cbJenis, 1, 0);
        gridTransaksi.add(new Label("ID Transaksi:"), 0, 1);
        gridTransaksi.add(tfId, 1, 1);
        gridTransaksi.add(new Label("Nama Pelanggan:"), 0, 2);
        gridTransaksi.add(tfNama, 1, 2);
        gridTransaksi.add(lblKhusus1, 0, 3);
        gridTransaksi.add(tfKhusus1, 1, 3);
        gridTransaksi.add(lblKhusus2, 0, 4);
        gridTransaksi.add(tfKhusus2, 1, 4);
        gridTransaksi.add(btnTambah, 1, 5);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik nama pelanggan untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Transaksi:"), tfCari);

        taDaftarTransaksi = new TextArea();
        taDaftarTransaksi.setEditable(false);
        taDaftarTransaksi.setPrefRowCount(8);
        taDaftarTransaksi.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarTransaksi, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridTransaksi, barCari, taDaftarTransaksi);
        rootDashboard.setCenter(kontenUtama);

        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        cbJenis.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            if ("Cuci Standar".equals(jenis)) {
                lblKhusus1.setText("Jenis Helm:");
                tfKhusus1.setPromptText("Full Face / Half Face");
                lblKhusus2.setText("Aroma Parfum:");
                tfKhusus2.setPromptText("Vanilla / Kopi / Lemon");
            } else if ("Cuci Premium".equals(jenis)) {
                lblKhusus1.setText("Jenis Coating:");
                tfKhusus1.setPromptText("Ceramic / Nano / Kaca");
                lblKhusus2.setText("Jumlah Layer:");
                tfKhusus2.setPromptText("Contoh: 2");
            } else {
                lblKhusus1.setText("Estimasi Menit:");
                tfKhusus1.setPromptText("Contoh: 15");
                lblKhusus2.setText("Prioritas VIP:");
                tfKhusus2.setPromptText("true / false");
            }
        });

        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String idStr = tfId.getText().trim();
                String nama = tfNama.getText().trim();
                String k1 = tfKhusus1.getText().trim();
                String k2 = tfKhusus2.getText().trim();

                if (idStr.isEmpty() || nama.isEmpty() || k1.isEmpty() || k2.isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                int idBaru = Integer.parseInt(idStr);

                if ("Cuci Standar".equals(jenis)) {
                    outletPusat.tambahTransaksi(new CuciStandar(idBaru, nama, k1, k2));
                } else if ("Cuci Premium".equals(jenis)) {
                    int layer = Integer.parseInt(k2);
                    outletPusat.tambahTransaksi(new CuciPremium(idBaru, nama, k1, layer));
                } else {
                    int menit = Integer.parseInt(k1);
                    boolean vip = Boolean.parseBoolean(k2);
                    outletPusat.tambahTransaksi(new CuciExpress(idBaru, nama, menit, vip));
                }

                tfId.clear();
                tfNama.clear();
                tfKhusus1.clear();
                tfKhusus2.clear();
                perbaruiTampilanTransaksi();
                lblStatusBar.setText("Sukses: Transaksi atas nama \"" + nama + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: ID Transaksi / Layer / Menit harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        btnSimpanFile.setOnAction(event -> {
            outletPusat.simpanDataKeFile();
            lblStatusBar.setText("Data transaksi & pelanggan berhasil disimpan ke data_kepalawangi.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanTransaksi();
            lblStatusBar.setText("Daftar transaksi berhasil dimuat ulang.");
        });

        btnLogout.setOnAction(event -> {
            outletPusat.simpanDataKeFile();
            primaryStage.setTitle("Kepala Wangi - Login Kasir");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        });

        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarTransaksi.setText(outletPusat.cariTransaksiLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan transaksi baru ke sistem.");
        });
        btnTambah.setOnMouseExited(event ->
                btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarTransaksi.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanTransaksi();
                lblStatusBar.setText("Double-click terdeteksi: Daftar transaksi disegarkan.");
            }
        });

        return new Scene(rootDashboard, 860, 560);
    }

    private void perbaruiTampilanTransaksi() {
        taDaftarTransaksi.setText(outletPusat.getSemuaTransaksiTeks());
        lblStatistik.setText(
                "Outlet: " + outletPusat.getNamaOutlet() + "\n\n"
                + "Total Transaksi : " + outletPusat.getJumlahTransaksi() + "\n"
                + "Total Pelanggan : " + outletPusat.getJumlahPelanggan()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}