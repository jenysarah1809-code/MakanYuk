/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

/**
 *
 * @author JENY SARAH C SILABAN
 */
package com.mycompany.makanyuk;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MakanYuk extends Application {

    private Restoran restonyaJeny;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarMenu;
    private TextField tfCari;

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
                System.out.println("Error Inisialisasi Menu: " + e.getMessage());
            }
        }

        if (restonyaJeny.getJumlahPelanggan() == 0) {
            restonyaJeny.tambahPelanggan(new Pelanggan("P001", "Jeny Sarah"));
            restonyaJeny.tambahPelanggan(new Pelanggan("P002", "Budi Santoso"));
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("MakanYuk - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            restonyaJeny.simpanDataKeFile();
            System.out.println("Aplikasi MakanYuk ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #8E1523;");

        Label lblJudul = new Label("MAKANYUK RESTO");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        Label lblSubjudul = new Label("Login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #ffffff;");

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
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #ffffff;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #F3B6B6; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 310);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Petugas: " + user);
                perbaruiTampilanMenu();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("MakanYuk - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(820);
                primaryStage.setMinHeight(540);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #ffffff;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #ffffff;");
            }
        };

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #ffffff;");
        });

        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #F3B6B6; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #D97878; -fx-text-fill: white; -fx-font-weight: bold;"));

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #ffffff;");
            }
        });

        return scene;
    }

    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #8E1523;");

        Label lblAppTitle = new Label("MAKANYUK DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Petugas: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #CE4F2F; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #E8AF88; -fx-border-color: #8E1523; -fx-border-width: 0 1 0 0;");

        Label lblPanel = new Label("PANEL KONTROL");
        lblPanel.setStyle("-fx-font-weight: bold; -fx-text-fill: #8E1523;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #8E1523;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar menu untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #8E1523;");

        sidebar.getChildren().addAll(lblPanel, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Menu Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #8E1523;");

        GridPane gridMenu = new GridPane();
        gridMenu.setHgap(10);
        gridMenu.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Makanan", "Minuman", "Dessert");
        cbJenis.setValue("Makanan");
        cbJenis.setPrefWidth(220);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Contoh: Mie Ayam");
        tfNama.setPrefWidth(220);

        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 15000");

        TextField tfStok = new TextField();
        tfStok.setPromptText("Contoh: 12");

        Label lblKhusus = new Label("Level Pedas:");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("Contoh: Level 2");

        Button btnTambah = new Button("Tambah Menu");
        btnTambah.setStyle("-fx-background-color: #F3B6B6; -fx-text-fill: #8E1523; -fx-font-weight: bold;");

        gridMenu.add(new Label("Jenis Menu:"), 0, 0);
        gridMenu.add(cbJenis, 1, 0);
        gridMenu.add(new Label("Nama Menu:"), 0, 1);
        gridMenu.add(tfNama, 1, 1);
        gridMenu.add(new Label("Harga (Rp):"), 0, 2);
        gridMenu.add(tfHarga, 1, 2);
        gridMenu.add(new Label("Stok:"), 0, 3);
        gridMenu.add(tfStok, 1, 3);
        gridMenu.add(lblKhusus, 0, 4);
        gridMenu.add(tfKhusus, 1, 4);
        gridMenu.add(btnTambah, 1, 5);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik nama menu untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Menu:"), tfCari);

        taDaftarMenu = new TextArea();
        taDaftarMenu.setEditable(false);
        taDaftarMenu.setPrefRowCount(8);
        taDaftarMenu.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarMenu, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridMenu, barCari, taDaftarMenu);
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
            if ("Makanan".equals(jenis)) {
                lblKhusus.setText("Level Pedas:");
                tfKhusus.setPromptText("Contoh: Level 2");
            } else if ("Minuman".equals(jenis)) {
                lblKhusus.setText("Ukuran (Reg/Lrg):");
                tfKhusus.setPromptText("Contoh: Regular");
            } else {
                lblKhusus.setText("Karakter Rasa:");
                tfKhusus.setPromptText("Contoh: Manis");
            }
        });

        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String nama = tfNama.getText().trim();
                String khusus = tfKhusus.getText().trim();

                if (nama.isEmpty() || tfHarga.getText().trim().isEmpty()
                        || tfStok.getText().trim().isEmpty() || khusus.isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                double harga = Double.parseDouble(tfHarga.getText().trim());
                int stok = Integer.parseInt(tfStok.getText().trim());

                if ("Makanan".equals(jenis)) {
                    restonyaJeny.tambahMenu(new Makanan(nama, harga, stok, khusus));
                } else if ("Minuman".equals(jenis)) {
                    restonyaJeny.tambahMenu(new Minuman(nama, harga, stok, khusus));
                } else {
                    restonyaJeny.tambahMenu(new Dessert(nama, harga, stok, khusus));
                }

                tfNama.clear();
                tfHarga.clear();
                tfStok.clear();
                tfKhusus.clear();
                perbaruiTampilanMenu();
                lblStatusBar.setText("Sukses: Menu \"" + nama + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Harga harus berupa angka dan Stok harus angka bulat!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        btnSimpanFile.setOnAction(event -> {
            restonyaJeny.simpanDataKeFile();
            lblStatusBar.setText("Data menu & pelanggan berhasil disimpan ke data_makanyuk.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanMenu();
            lblStatusBar.setText("Daftar menu berhasil dimuat ulang.");
        });

        btnLogout.setOnAction(event -> {
            restonyaJeny.simpanDataKeFile();
            primaryStage.setTitle("MakanYuk - Login Petugas");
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
            taDaftarMenu.setText(restonyaJeny.cariMenuLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #E29B6A; -fx-text-fill: #8E1523; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan menu baru ke restoran.");
        });
        btnTambah.setOnMouseExited(event ->
                btnTambah.setStyle("-fx-background-color: #F3B6B6; -fx-text-fill: #8E1523; -fx-font-weight: bold;"));

        taDaftarMenu.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanMenu();
                lblStatusBar.setText("Double-click terdeteksi: Daftar menu disegarkan.");
            }
        });

        return new Scene(rootDashboard, 860, 560);
    }

    private void perbaruiTampilanMenu() {
        taDaftarMenu.setText(restonyaJeny.getSemuaMenuTeks());
        lblStatistik.setText(
                "Nama: " + restonyaJeny.getNamaRestoran() + "\n"
                + "Total Menu     : " + restonyaJeny.getJumlahMenu() + "\n"
                + "Total Pelanggan: " + restonyaJeny.getJumlahPelanggan()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}