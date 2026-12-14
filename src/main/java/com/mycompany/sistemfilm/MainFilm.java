package com.mycompany.sistemfilm;

import com.mycompany.sistemfilm.controller.DashboardController;
import com.mycompany.sistemfilm.controller.LoginController;
import com.mycompany.sistemfilm.model.CatatFilm;
import com.mycompany.sistemfilm.view.DialogHelper;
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
 * Bootstrapper utama aplikasi JavaFX yang memuat FXML secara non-statis
 * dan melakukan Dependency Injection Model ke setiap Controller.
 *
 * @author Ghulaman Zakia Al Falah
 * @version 2.0
 */
public class MainFilm extends Application {

    private static final String PATH_LOGIN_FXML = "/fxml/LoginView.fxml";
    private static final String PATH_DASHBOARD_FXML = "/fxml/DashboardView.fxml";

    private CatatFilm tracker;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.tracker = new CatatFilm("CatatFILM Pro");
        tracker.bukaSistem();

        try {
            tracker.muatDataDariFile();
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.showAlert(AlertType.WARNING, "Peringatan Muat Data",
                    "Gagal memuat data awal: " + e.getMessage());
        }

        primaryStage.setOnCloseRequest(event -> {
            event.consume();
            if (DialogHelper.showConfirm("Konfirmasi Keluar", "Tutup Aplikasi CatatFILM",
                    "Simpan data terbaru sebelum menutup aplikasi?")) {
                try {
                    tracker.simpanDataKeFile();
                } catch (IOException e) {
                    DialogHelper.showAlert(AlertType.ERROR, "Gagal Menyimpan", e.getMessage());
                }
                primaryStage.close();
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
            sceneLogin.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });

            primaryStage.setTitle("CatatFILM - Login Admin");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.showAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat LoginView.fxml: " + e.getMessage());
        }
    }

    private void tampilkanDashboard(String namaAdmin) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_DASHBOARD_FXML));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(tracker, namaAdmin, this::tampilkanLogin);

            Scene sceneDashboard = new Scene(root, 960, 650);
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData
            );

            primaryStage.setTitle("CatatFILM - Dashboard Utama");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.showAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat DashboardView.fxml: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}