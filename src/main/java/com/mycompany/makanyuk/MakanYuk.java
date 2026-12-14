package com.mycompany.makanyuk;

import com.mycompany.makanyuk.controller.DashboardController;
import com.mycompany.makanyuk.model.Restoran;
import com.mycompany.makanyuk.view.DialogHelper;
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
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Kelas utama (Bootstrapper) aplikasi MakanYuk berbasis arsitektur MVC JavaFX.
 *
 * @author Jeny Sarah Chantika Silaban
 * @version 2.0
 */
public class MakanYuk extends Application {

    private static final String PATH_DASHBOARD_FXML = "/fxml/DashboardView.fxml";
    private static final String USERNAME_ADMIN = "admin";
    private static final String PASSWORD_ADMIN = "1234";

    private Restoran restonyaJeny;
    private Stage primaryStage;
    private Scene sceneLogin;

    // [MVC - View/Bootstrapper & JavaFX]: Menyiapkan Stage/Scene login & DashboardView.fxml, menyuntikkan Restoran ke Controller, serta mengatur simpan otomatis.
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.restonyaJeny = new Restoran("MakanYuk Resto Lampung");

        try {
            restonyaJeny.muatDataDariFile();
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan Muat Data",
                    "Gagal memuat data awal dari berkas: " + e.getMessage());
        }

        primaryStage.setOnCloseRequest(event -> {
            try {
                restonyaJeny.simpanDataKeFile();
            } catch (Exception e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                        "Data gagal disimpan saat menutup aplikasi: " + e.getMessage());
            }
        });

        this.sceneLogin = buatSceneLogin();
        tampilkanLogin();
        primaryStage.show();
    }

    private void tampilkanLogin() {
        primaryStage.setTitle("MakanYuk - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(330);
        primaryStage.setWidth(420);
        primaryStage.setHeight(330);
        primaryStage.centerOnScreen();
    }

    private void tampilkanDashboard(String namaPetugas) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_DASHBOARD_FXML));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(restonyaJeny, namaPetugas, this::tampilkanLogin);

            Scene sceneDashboard = new Scene(root, 960, 660);
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData
            );

            primaryStage.setTitle("MakanYuk - Dashboard Utama");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(820);
            primaryStage.setMinHeight(540);
            primaryStage.centerOnScreen();
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat DashboardView.fxml: " + e.getMessage());
        }
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(14);
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setPadding(new Insets(28));
        rootLogin.setStyle("-fx-background-color: #8E1523;");

        Label lblJudul = new Label("MAKANYUK RESTO");
        lblJudul.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        Label lblSub = new Label("Login menggunakan akun petugas (admin / 1234)");
        lblSub.setStyle("-fx-text-fill: #F3B6B6; -fx-font-size: 12px;");

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);

        TextField tfUser = new TextField();
        tfUser.setPromptText("Masukkan username...");
        tfUser.setPrefWidth(220);
        tfUser.setStyle("-fx-background-color: white;");

        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Masukkan password...");
        pfPass.setPrefWidth(220);
        pfPass.setStyle("-fx-background-color: white;");

        Label lblUser = new Label("Username:");
        lblUser.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        Label lblPass = new Label("Password:");
        lblPass.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        grid.add(lblUser, 0, 0);
        grid.add(tfUser, 1, 0);
        grid.add(lblPass, 0, 1);
        grid.add(pfPass, 1, 1);

        Button btnMasuk = new Button("Masuk");
        btnMasuk.setPrefWidth(105);
        btnMasuk.setStyle("-fx-background-color: #F3B6B6; -fx-text-fill: #8E1523; -fx-font-weight: bold;");

        Button btnReset = new Button("Reset");
        btnReset.setPrefWidth(105);
        btnReset.setStyle("-fx-background-color: #E29B6A; -fx-text-fill: #8E1523; -fx-font-weight: bold;");

        HBox boxTombol = new HBox(12, btnMasuk, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        Label lblTips = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblTips.setStyle("-fx-text-fill: #E29B6A; -fx-font-size: 11px;");

        Runnable aksiLogin = () -> {
            String user = tfUser.getText().trim();
            String pass = pfPass.getText();
            if (user.equalsIgnoreCase(USERNAME_ADMIN) && pass.equals(PASSWORD_ADMIN)) {
                tfUser.clear();
                pfPass.clear();
                tampilkanDashboard(user);
            } else {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Login Gagal",
                        "Username atau Password Salah",
                        "Gunakan akun petugas bawaan: admin / 1234.");
            }
        };

        btnMasuk.setOnAction(e -> aksiLogin.run());
        btnReset.setOnAction(e -> {
            tfUser.clear();
            pfPass.clear();
            tfUser.requestFocus();
        });

        rootLogin.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                aksiLogin.run();
            } else if (event.getCode() == KeyCode.ESCAPE) {
                tfUser.clear();
                pfPass.clear();
            }
        });

        rootLogin.getChildren().addAll(lblJudul, lblSub, grid, boxTombol, lblTips);
        return new Scene(rootLogin, 420, 330);
    }

    public static void main(String[] args) {
        launch(args);
    }
}