import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainFilm extends Application {

    private CatatFilm tracker;
    private Stage primaryStage;
    private Scene sceneLogin;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        tracker = new CatatFilm("CatatFILM Pro");
        tracker.bukaSistem();
        tracker.muatDataDariFile();

        sceneLogin = buatSceneLogin();

        primaryStage.setTitle("CatatFILM - Login Admin");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();

        // WindowEvent: Mencegah penutupan langsung dengan event.consume() + Konfirmasi
        primaryStage.setOnCloseRequest(event -> {
            event.consume();
            if (DialogHelper.showConfirm("Konfirmasi Keluar", "Tutup Aplikasi CatatFILM",
                    "Simpan data terbaru sebelum menutup aplikasi?")) {
                tracker.simpanDataKeFile();
                primaryStage.close();
            }
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("CATATFILM MANAGER");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(8); grid.setAlignment(Pos.CENTER);

        TextField tfUser = new TextField();
        tfUser.setPromptText("Username (admin)");
        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Password (1234)");
        Label lblErrLogin = new Label("");
        lblErrLogin.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 11px;");

        grid.add(new Label("Username:"), 0, 0); grid.add(tfUser, 1, 0);
        grid.add(new Label("Password:"), 0, 1); grid.add(pfPass, 1, 1);

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        Button btnReset = new Button("Reset");
        HBox boxBtn = new HBox(10, btnLogin, btnReset);
        boxBtn.setAlignment(Pos.CENTER);

        root.getChildren().addAll(lblJudul, new Label("Login Admin (admin / 1234)"), grid, lblErrLogin, boxBtn);
        Scene scene = new Scene(root, 400, 290);

        Runnable prosesLogin = () -> {
            String u = tfUser.getText().trim();
            String p = pfPass.getText();
            if (u.isEmpty() || p.isEmpty()) {
                lblErrLogin.setText("Username dan password tidak boleh kosong!");
                return;
            }
            if (u.equalsIgnoreCase("admin") && p.equals("1234")) {
                lblErrLogin.setText("");
                tfUser.clear(); pfPass.clear();
                bukaDashboardFXML(u);
            } else {
                lblErrLogin.setText("Username atau password salah!");
                DialogHelper.showAlert(AlertType.ERROR, "Login Gagal", "Gunakan akun admin / 1234.");
            }
        };

        btnLogin.setOnAction(e -> prosesLogin.run());
        pfPass.setOnAction(e -> prosesLogin.run());
        btnReset.setOnAction(e -> { tfUser.clear(); pfPass.clear(); lblErrLogin.setText(""); });

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                tfUser.clear(); pfPass.clear(); lblErrLogin.setText("Form direset [ESC].");
            }
        });

        return scene;
    }

    private void bukaDashboardFXML(String admin) {
        try {
            URL fxmlUrl = getClass().getResource("/DashboardView.fxml");
            if (fxmlUrl == null) {
                throw new IOException("File DashboardView.fxml tidak ditemukan di src/main/resources/.");
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent rootDashboard = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(tracker, admin, () -> {
                primaryStage.setTitle("CatatFILM - Login Admin");
                primaryStage.setScene(sceneLogin);
                primaryStage.setResizable(false);
                primaryStage.setWidth(400);
                primaryStage.setHeight(320);
                primaryStage.centerOnScreen();
            });

            primaryStage.setTitle("CatatFILM - Dashboard Utama");
            primaryStage.setScene(new Scene(rootDashboard, 960, 650));
            primaryStage.setResizable(true);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.showAlert(AlertType.ERROR, "Gagal Memuat Tampilan",
                    "FXMLLoader Error", e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}