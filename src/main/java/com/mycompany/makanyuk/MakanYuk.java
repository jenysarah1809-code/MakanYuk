/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

/**
 *
 * @author JENY SARAH C SILABAN
 */
package com.mycompany.makanyuk;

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
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public class MakanYuk extends Application {

    private Restoran restonyaJeny;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;
    private DashboardController dashboardController;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        restonyaJeny = new Restoran("MakanYuk Resto Lampung");
        restonyaJeny.bukaRestoran();
        restonyaJeny.muatDataDariFile();

        if (restonyaJeny.getJumlahMenu() == 0) {
            try {
                restonyaJeny.tambahMenu(new Makanan("Nasi Goreng", 25000, 10, "Level 2"));
                restonyaJeny.tambahMenu(new Minuman("Es Teh Manis", 5000, 25, "Regular"));
                restonyaJeny.tambahMenu(new Dessert("Pudding Coklat", 12000, 15, "Manis"));
                restonyaJeny.tambahMenu(new Makanan("Ayam Geprek", 20000, 8, "Level 3"));
            } catch (Exception e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Error Inisialisasi", e.getMessage());
            }
        }

        if (restonyaJeny.getJumlahPelanggan() == 0) {
            restonyaJeny.tambahPelanggan(new Pelanggan("P001", "Jeny Sarah", "jeny@makanyuk.id"));
            restonyaJeny.tambahPelanggan(new Pelanggan("P002", "Budi Santoso", "budi@makanyuk.id"));
        }

        sceneLogin = buatSceneLogin();

        try {
            URL fxmlUrl = getClass().getResource("/fxml/DashboardView.fxml");
            if (fxmlUrl == null) {
                throw new IOException("File DashboardView.fxml tidak ditemukan di resources.");
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent rootDashboard = loader.load();
            dashboardController = loader.getController();
            sceneDashboard = new Scene(rootDashboard, 960, 660);
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Memuat FXML",
                    "Terjadi kesalahan saat memuat DashboardView.fxml", e.getMessage());
            return;
        }

        primaryStage.setTitle("MakanYuk - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest((WindowEvent event) -> {
            boolean yakinKeluar = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Tutup Aplikasi",
                    "Keluar dari MakanYuk",
                    "Simpan data ke file (.dat) dan tutup aplikasi sekarang?");
            if (!yakinKeluar) {
                event.consume();
            } else {
                restonyaJeny.simpanDataKeFile();
            }
        });

        primaryStage.show();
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

        Label lblUser = new Label("Username:");
        lblUser.setStyle("-fx-text-fill: #F3B6B6; -fx-font-weight: bold;");
        TextField tfUser = new TextField();
        tfUser.setPromptText("Masukkan username...");
        tfUser.setPrefWidth(220);
        tfUser.setStyle("-fx-background-color: white; -fx-text-fill: #1f2937;");

        Label lblPass = new Label("Password:");
        lblPass.setStyle("-fx-text-fill: #F3B6B6; -fx-font-weight: bold;");
        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Masukkan password...");
        pfPass.setPrefWidth(220);
        pfPass.setStyle("-fx-background-color: white; -fx-text-fill: #1f2937;");

        grid.add(lblUser, 0, 0);
        grid.add(tfUser, 1, 0);
        grid.add(lblPass, 0, 1);
        grid.add(pfPass, 1, 1);

        Button btnMasuk = new Button("Masuk");
        btnMasuk.setPrefWidth(105);
        btnMasuk.setStyle("-fx-background-color: #F3B6B6; -fx-text-fill: #8E1523; -fx-font-weight: bold;");

        Button btnReset = new Button("Reset");
        btnReset.setPrefWidth(105);
        btnReset.setStyle("-fx-background-color: #E29B6A; -fx-text-fill: #4a0b12; -fx-font-weight: bold;");

        HBox boxTombol = new HBox(12, btnMasuk, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        Label lblTips = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblTips.setStyle("-fx-text-fill: #E29B6A; -fx-font-size: 11px;");

        Runnable aksiLogin = () -> {
            String user = tfUser.getText().trim();
            String pass = pfPass.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                tfUser.clear();
                pfPass.clear();

                dashboardController.initData(restonyaJeny, user, () -> {
                    primaryStage.setTitle("MakanYuk - Login Petugas");
                    primaryStage.setScene(sceneLogin);
                    primaryStage.setResizable(false);
                    primaryStage.setMinWidth(420);
                    primaryStage.setMinHeight(330);
                    primaryStage.setWidth(420);
                    primaryStage.setHeight(330);
                    primaryStage.centerOnScreen();
                });

                primaryStage.setTitle("MakanYuk - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(860);
                primaryStage.setMinHeight(580);
                primaryStage.centerOnScreen();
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