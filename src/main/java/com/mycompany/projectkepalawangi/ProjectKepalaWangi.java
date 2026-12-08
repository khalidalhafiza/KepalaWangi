package com.mycompany.projectkepalawangi;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ProjectKepalaWangi extends Application {

    private OutletKepalaWangi outletPusat;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;
    private DashboardController dashboardController;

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
                outletPusat.tambahPelanggan(new Pelanggan("P001", "El Iman", "iman@mail.com"));
                outletPusat.tambahPelanggan(new Pelanggan("P002", "Garaa Ga", "garaa@mail.com"));
            } catch (Exception e) {
                System.out.println("Error inisialisasi: " + e.getMessage());
            }
        }

        sceneLogin = buatSceneLogin();
        muatSceneDashboardFXML();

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

    private void muatSceneDashboardFXML() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/mycompany/projectkepalawangi/DashboardView.fxml")
            );
            Parent rootDashboard = loader.load();
            dashboardController = loader.getController();
            sceneDashboard = new Scene(rootDashboard, 980, 680);
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Gagal Memuat FXML",
                    "IOException / LoadException",
                    "Tidak dapat memuat DashboardView.fxml: " + e.getMessage()
            );
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Kesalahan Sistem",
                    "Gagal Inisialisasi Dashboard",
                    e.getMessage()
            );
        }
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("CUCI HELM KEPALA WANGI");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        Label lblSubjudul = new Label("Login kasir (admin / 1234)");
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

            if (user.isEmpty() || pass.isEmpty()) {
                lblInfoLogin.setText("Username dan password wajib diisi!");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong", "Username dan password tidak boleh kosong.");
                return;
            }

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                if (sceneDashboard == null || dashboardController == null) {
                    muatSceneDashboardFXML();
                }
                if (sceneDashboard != null && dashboardController != null) {
                    dashboardController.initData(outletPusat, user, () -> {
                        primaryStage.setTitle("Kepala Wangi - Login Kasir");
                        primaryStage.setScene(sceneLogin);
                        primaryStage.setResizable(false);
                        primaryStage.setMinWidth(420);
                        primaryStage.setMinHeight(320);
                        primaryStage.setWidth(420);
                        primaryStage.setHeight(330);
                        primaryStage.centerOnScreen();
                    });

                    primaryStage.setTitle("Kepala Wangi - Dashboard Utama");
                    primaryStage.setScene(sceneDashboard);
                    primaryStage.setResizable(true);
                    primaryStage.setMinWidth(860);
                    primaryStage.setMinHeight(580);
                    primaryStage.centerOnScreen();

                    tfUsername.clear();
                    pfPassword.clear();
                    lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                    lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
                }
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
                DialogHelper.tampilkanAlert(
                        AlertType.ERROR,
                        "Login Gagal",
                        "Kredensial Tidak Sesuai",
                        "Gunakan username 'admin' dan password '1234'."
                );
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

    public static void main(String[] args) {
        launch(args);
    }
}