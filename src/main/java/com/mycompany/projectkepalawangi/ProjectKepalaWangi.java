package com.mycompany.projectkepalawangi;

import com.mycompany.projectkepalawangi.controller.DashboardController;
import com.mycompany.projectkepalawangi.controller.LoginController;
import com.mycompany.projectkepalawangi.model.CuciExpress;
import com.mycompany.projectkepalawangi.model.CuciPremium;
import com.mycompany.projectkepalawangi.model.CuciStandar;
import com.mycompany.projectkepalawangi.model.OutletKepalaWangi;
import com.mycompany.projectkepalawangi.model.Pelanggan;
import com.mycompany.projectkepalawangi.view.DialogHelper;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

/**
 * Kelas utama aplikasi JavaFX yang menginisialisasi Model, memuat FXML via {@link FXMLLoader},
 * serta menyuntikkan dependensi ke Controller.
 *
 * @author Tim ProjectKepalaWangi
 * @version 2.0
 */
public class ProjectKepalaWangi extends Application {
    private static final String PATH_LOGIN_FXML = "/fxml/LoginView.fxml";
    private static final String PATH_DASHBOARD_FXML = "/fxml/DashboardView.fxml";

    private OutletKepalaWangi outletPusat;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.outletPusat = new OutletKepalaWangi("Kepala Wangi Outlet Utama");
        this.outletPusat.bukaOutlet();
        
        try {
            this.outletPusat.muatDataDariFile();
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Peringatan Muat Data",
                    "Gagal memuat data awal dari berkas: " + e.getMessage()
            );
        }

        if (this.outletPusat.getJumlahTransaksi() == 0 && this.outletPusat.getJumlahPelanggan() == 0) {
            try {
                outletPusat.tambahTransaksi(new CuciStandar(101, "Iman", "Full Face", "Vanilla"));
                outletPusat.tambahTransaksi(new CuciPremium(102, "Garaa", "Ceramic", 2));
                outletPusat.tambahTransaksi(new CuciExpress(103, "Mesi", 15, true));
                outletPusat.tambahPelanggan(new Pelanggan("P001", "El Iman", "iman@mail.com"));
                outletPusat.tambahPelanggan(new Pelanggan("P002", "Garaa Ga", "garaa@mail.com"));
            } catch (IllegalArgumentException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Error Inisialisasi", e.getMessage());
            }
        }

        primaryStage.setOnCloseRequest(event -> {
            try {
                outletPusat.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(
                        AlertType.ERROR,
                        "Gagal Menyimpan",
                        "Data gagal disimpan saat menutup aplikasi: " + e.getMessage()
                );
            }
        });

        tampilkanLogin();
        primaryStage.show();
    }

    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_LOGIN_FXML));
            Parent root = loader.load();
            LoginController controller = loader.getController();
            controller.setOnLoginSuccess(this::tampilkanDashboard);

            Scene sceneLogin = new Scene(root, 420, 300);
            sceneLogin.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });

            primaryStage.setTitle("Kepala Wangi - Login Kasir");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Kesalahan Memuat View",
                    "Gagal memuat LoginView.fxml: " + e.getMessage()
            );
        }
    }

    private void tampilkanDashboard(String namaKasir) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_DASHBOARD_FXML));
            Parent root = loader.load();
            DashboardController controller = loader.getController();
            controller.initData(outletPusat, namaKasir, this::tampilkanLogin);

            Scene sceneDashboard = new Scene(root, 980, 680);
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData
            );

            primaryStage.setTitle("Kepala Wangi - Dashboard Utama");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(860);
            primaryStage.setMinHeight(580);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Kesalahan Memuat View",
                    "Gagal memuat DashboardView.fxml: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}