/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.makanyuk;

/**
 *
 * @author JENY SARAH C SILABAN
 */

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private Restoran restonyaJeny;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    @FXML private Label lblJudulResto;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    @FXML private ToggleGroup tgJenisMenu;
    @FXML private RadioButton rbMakanan;
    @FXML private RadioButton rbMinuman;
    @FXML private RadioButton rbDessert;

    @FXML private TextField tfNamaMenu;
    @FXML private Label lblErrorNama;
    @FXML private TextField tfHarga;
    @FXML private Label lblErrorHarga;
    @FXML private TextField tfStok;
    @FXML private Label lblErrorStok;
    @FXML private ComboBox<String> cbKategori;
    @FXML private Label lblErrorKategori;
    @FXML private DatePicker dpTanggalMasuk;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private Label lblErrorKhusus;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkTersedia;

    @FXML private TextField tfCariMenu;
    @FXML private ListView<String> lvMenu;

    @FXML private TextField tfIdPelanggan;
    @FXML private Label lblErrorIdPelanggan;
    @FXML private TextField tfNamaPelanggan;
    @FXML private Label lblErrorNamaPelanggan;
    @FXML private TextField tfEmailPelanggan;
    @FXML private Label lblErrorEmailPelanggan;
    @FXML private CheckBox chkSetujuAturan;
    @FXML private Label lblErrorSetuju;
    @FXML private ListView<String> lvPelanggan;

    @FXML private TextField tfIdPinjam;
    @FXML private ComboBox<String> cbPilihMenu;
    @FXML private DatePicker dpTanggalPesan;
    @FXML private TextArea taLogTransaksi;

    @FXML
    public void initialize() {
        cbKategori.getItems().addAll("Makanan Utama", "Minuman Segar", "Camilan & Dessert", "Paket Hemat");
        dpTanggalMasuk.setValue(LocalDate.now());
        dpTanggalPesan.setValue(LocalDate.now());
    }

    public void initData(Restoran resto, String namaPetugas, Runnable onLogout) {
        this.restonyaJeny = resto;
        this.onLogoutCallback = onLogout;
        lblJudulResto.setText(restonyaJeny.getNamaRestoran().toUpperCase());
        lblPetugasAktif.setText("Petugas: " + namaPetugas);
        refreshSemuaTampilan();
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbMakanan.isSelected()) {
            lblKhusus.setText("Level Pedas:");
            tfKhusus.setPromptText("Contoh: Level 2");
        } else if (rbMinuman.isSelected()) {
            lblKhusus.setText("Ukuran (Reg/Lrg):");
            tfKhusus.setPromptText("Contoh: Regular");
        } else {
            lblKhusus.setText("Karakter Rasa:");
            tfKhusus.setPromptText("Contoh: Manis");
        }
        lblErrorKhusus.setText("");
        tfKhusus.setStyle("");
    }

    @FXML
    private void handleAksiMenu(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahMenu".equals(sumber.getId())) {
            prosesTambahMenu();
        } else if ("btnResetMenu".equals(sumber.getId())) {
            resetFormMenu();
            lblStatusBar.setText("Form menu dibersihkan.");
        }
    }

    @FXML
    private void handleKeyFormMenu(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahMenu();
        }
    }

    private void prosesTambahMenu() {
        bersihkanErrorMenu();
        boolean isValid = true;

        String nama = tfNamaMenu.getText().trim();
        String teksHarga = tfHarga.getText().trim();
        String teksStok = tfStok.getText().trim();
        String kategori = cbKategori.getValue();
        LocalDate tglMasuk = dpTanggalMasuk.getValue();
        String khusus = tfKhusus.getText().trim();

        if (nama.isEmpty()) {
            setErrorField(tfNamaMenu, lblErrorNama, "Nama menu wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaMenu, lblErrorNama, "Nama menu minimal 3 karakter.");
            isValid = false;
        }

        if (teksHarga.isEmpty()) {
            setErrorField(tfHarga, lblErrorHarga, "Harga wajib diisi.");
            isValid = false;
        }

        if (teksStok.isEmpty()) {
            setErrorField(tfStok, lblErrorStok, "Stok wajib diisi.");
            isValid = false;
        }

        if (kategori == null) {
            cbKategori.setStyle("-fx-border-color: #dc2626;");
            lblErrorKategori.setText("Pilih salah satu kategori.");
            isValid = false;
        }

        if (tglMasuk == null) {
            dpTanggalMasuk.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal masuk wajib dipilih.");
            isValid = false;
        } else if (tglMasuk.isAfter(LocalDate.now())) {
            dpTanggalMasuk.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal masuk tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (khusus.isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Kolom atribut khusus wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Menu Belum Lengkap",
                    "Periksa kembali kolom yang ditandai merah sebelum menyimpan.");
            return;
        }

        try {
            double harga = Double.parseDouble(teksHarga);
            int stok = Integer.parseInt(teksStok);

            if (harga <= 0) {
                throw new IllegalArgumentException("Harga menu harus lebih besar dari 0.");
            }
            if (stok < 0) {
                throw new IllegalArgumentException("Stok menu tidak boleh negatif.");
            }

            Menu menuBaru;
            if (rbMakanan.isSelected()) {
                menuBaru = new Makanan(nama, harga, stok, khusus);
            } else if (rbMinuman.isSelected()) {
                menuBaru = new Minuman(nama, harga, stok, khusus);
            } else {
                menuBaru = new Dessert(nama, harga, stok, khusus);
            }

            menuBaru.setKategori(kategori);
            menuBaru.setTanggalMasuk(tglMasuk);
            menuBaru.setSinopsis(taCatatan.getText().trim());
            menuBaru.setTersedia(chkTersedia.isSelected());

            restonyaJeny.tambahMenu(menuBaru);
            resetFormMenu();
            refreshSemuaTampilan();
            lblStatusBar.setText("Menu \"" + nama + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Menu berhasil ditambahkan ke " + restonyaJeny.getNamaRestoran() + ".");
        } catch (NumberFormatException e) {
            setErrorField(tfHarga, lblErrorHarga, "Pastikan harga angka & stok angka bulat.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi",
                    "Kolom Harga harus berupa angka dan Stok harus berupa angka bulat.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfHarga, lblErrorHarga, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar",
                    "Nilai Tidak Valid", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Gagal Menambahkan Menu", e.getMessage());
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListMenu(tfCariMenu.getText());
        lblStatusBar.setText("Filter aktif: \"" + tfCariMenu.getText() + "\"");
    }

    @FXML
    private void handleKlikDaftarMenu(MouseEvent event) {
        int idxList = lvMenu.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            return;
        }
        Menu terpilih = restonyaJeny.getMenuInt(indeksTampil.get(idxList));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Menu",
                    terpilih.getNama(), terpilih.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f).",
                    terpilih.getNama(), event.getX(), event.getY()));
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Menu (Exact)", "Pencarian Nama Tepat",
                "Masukkan nama lengkap menu:", "");

        hasil.ifPresent(namaCari -> {
            if (namaCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong",
                        "Nama menu pencarian tidak boleh kosong.");
                return;
            }
            try {
                Menu ditemukan = restonyaJeny.cariMenuObjek(namaCari);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Menu Ditemukan",
                        ditemukan.getNama(), ditemukan.getDetailLengkap());
            } catch (MenuTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan",
                        "Custom Exception Tertangkap", e.getMessage());
            }
        });
    }

    @FXML
    private void handlePilihDiskon(ActionEvent event) {
        try {
            int idxList = lvMenu.getSelectionModel().getSelectedIndex();
            if (idxList < 0) {
                throw new NullPointerException("Pilih terlebih dahulu satu menu pada daftar sebelum mengecek diskon.");
            }
            Menu terpilih = restonyaJeny.getMenuInt(indeksTampil.get(idxList));
            if (!(terpilih instanceof BisaDiskon)) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Didukung",
                        "Menu \"" + terpilih.getNama() + "\" tidak menerapkan kontrak BisaDiskon.");
                return;
            }

            List<Integer> pilihanDiskon = List.of(10, 15, 20, 25, 50);
            Optional<Integer> hasilDiskon = DialogHelper.tampilkanPilihan(
                    "Simulasi Diskon", "Diskon untuk: " + terpilih.getNama(),
                    "Pilih persentase diskon (%):", 10, pilihanDiskon);

            hasilDiskon.ifPresent(persen -> {
                double hargaAkhir = ((BisaDiskon) terpilih).hitungDiskon(persen);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Hasil Diskon",
                        "Diskon " + persen + "% untuk " + terpilih.getNama(),
                        String.format("Harga Awal : Rp %,.0f%nHarga Diskon: Rp %,.0f",
                                terpilih.getHarga(), hargaAkhir));
            });
        } catch (NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    @FXML
    private void handleHapusMenu(ActionEvent event) {
        int idxList = lvMenu.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih menu yang ingin dihapus dari daftar terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        Menu target = restonyaJeny.getMenuInt(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Menu: " + target.getNama(),
                "Apakah Anda yakin ingin menghapus menu ini dari daftar?");

        if (setuju) {
            restonyaJeny.hapusMenu(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Menu \"" + target.getNama() + "\" telah dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus",
                    "Data menu berhasil dihapus.");
        }
    }

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetPelanggan".equals(sumber.getId())) {
            resetFormPelanggan();
            return;
        }

        bersihkanErrorPelanggan();
        boolean isValid = true;

        String id = tfIdPelanggan.getText().trim();
        String nama = tfNamaPelanggan.getText().trim();
        String email = tfEmailPelanggan.getText().trim();

        if (id.isEmpty()) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID Pelanggan wajib diisi.");
            isValid = false;
        } else if (!id.matches("[A-Za-z0-9]{3,12}")) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID harus 3-12 karakter huruf/angka tanpa spasi.");
            isValid = false;
        } else if (restonyaJeny.isIdPelangganTerdaftar(id)) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID \"" + id + "\" sudah terdaftar.");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama lengkap wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama minimal 3 karakter.");
            isValid = false;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            setErrorField(tfEmailPelanggan, lblErrorEmailPelanggan, "Format email tidak valid (cth: nama@email.com).");
            isValid = false;
        }

        if (!chkSetujuAturan.isSelected()) {
            lblErrorSetuju.setText("Wajib menyetujui ketentuan pemesanan.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Pelanggan Gagal",
                    "Periksa kembali kolom ID, Nama, Email, dan centang persetujuan.");
            return;
        }

        restonyaJeny.tambahPelanggan(new Pelanggan(id, nama, email));
        resetFormPelanggan();
        refreshSemuaTampilan();
        lblStatusBar.setText("Pelanggan baru terdaftar: " + nama + " (" + id + ")");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                "Pelanggan " + nama + " berhasil didaftarkan ke sistem.");
    }

    @FXML
    private void handleProsesPesanan(ActionEvent event) {
        String id = tfIdPinjam.getText().trim();
        int idxMenu = cbPilihMenu.getSelectionModel().getSelectedIndex();
        LocalDate tglPesan = dpTanggalPesan.getValue();

        if (id.isEmpty() || idxMenu < 0 || tglPesan == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Belum Lengkap",
                    "Lengkapi ID pelanggan, pilihan menu, dan tanggal pesanan.");
            return;
        }

        Pelanggan pemesan = restonyaJeny.getPelanggan(id);
        if (pemesan == null) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Pelanggan Tidak Ditemukan",
                    "ID \"" + id + "\" belum terdaftar. Daftarkan di tab Manajemen Pelanggan terlebih dahulu.");
            return;
        }

        Menu item = restonyaJeny.getMenuInt(idxMenu);
        if (!item.isTersedia() || item.getStok() <= 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Menu Tidak Tersedia",
                    "Menu \"" + item.getNama() + "\" sedang tidak tersedia atau stok habis.");
            return;
        }

        String struk = TransaksiPesanan.prosesPesananGUI(pemesan, item, tglPesan);
        taLogTransaksi.setText(restonyaJeny.bacaLogTransaksiTeks());
        lblStatusBar.setText("Transaksi pesanan dicatat untuk " + pemesan.getNama() + ".");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Pesanan",
                "Transaksi Berhasil", struk);
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogTransaksi.setText(restonyaJeny.bacaLogTransaksiTeks());
        lblStatusBar.setText("File log_transaksi.txt berhasil dimuat ulang.");
    }

    @FXML
    private void handleUbahNamaResto(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Restoran", "Pembaruan Identitas Sistem",
                "Masukkan nama restoran baru:", restonyaJeny.getNamaRestoran());

        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Terlalu Pendek",
                        "Nama restoran minimal 3 karakter.");
                return;
            }
            restonyaJeny.setNamaRestoran(namaBaru.trim());
            lblJudulResto.setText(restonyaJeny.getNamaRestoran().toUpperCase());
            lblStatusBar.setText("Nama restoran diubah menjadi: " + namaBaru.trim());
            refreshSemuaTampilan();
        });
    }

    @FXML
    public void handleSimpanData() {
        restonyaJeny.simpanDataKeFile();
        lblStatusBar.setText("Data menu & pelanggan disimpan ke data_makanyuk.dat.");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                "Seluruh data menu dan pelanggan telah disimpan ke data_makanyuk.dat.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");

        if (setuju && onLogoutCallback != null) {
            restonyaJeny.simpanDataKeFile();
            onLogoutCallback.run();
        }
    }

    private void refreshSemuaTampilan() {
        muatListMenu(tfCariMenu.getText());

        lvPelanggan.getItems().clear();
        for (Pelanggan p : restonyaJeny.getDaftarPelanggan()) {
            lvPelanggan.getItems().add(p.getIdPelanggan() + " - " + p.getNama() + " (" + p.getEmail() + ")");
        }

        cbPilihMenu.getItems().clear();
        for (Menu m : restonyaJeny.getDaftarMenu()) {
            cbPilihMenu.getItems().add(m.getNama() + " [" + m.getKategori() + "]");
        }

        taLogTransaksi.setText(restonyaJeny.bacaLogTransaksiTeks());
        lblStatistik.setText("Menu: " + restonyaJeny.getJumlahMenu()
                + " | Pelanggan: " + restonyaJeny.getJumlahPelanggan());
    }

    private void muatListMenu(String filter) {
        lvMenu.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        ArrayList<Menu> semua = restonyaJeny.getDaftarMenu();

        for (int i = 0; i < semua.size(); i++) {
            Menu m = semua.get(i);
            if (kunci.isEmpty() || m.getNama().toLowerCase().contains(kunci)) {
                lvMenu.getItems().add((indeksTampil.size() + 1) + ". " + m.getInfoTeks()
                        + " [" + m.getKategori() + "]");
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle("-fx-border-color: #dc2626;");
        labelError.setText(pesan);
    }

    private void bersihkanErrorMenu() {
        tfNamaMenu.setStyle("");
        lblErrorNama.setText("");
        tfHarga.setStyle("");
        lblErrorHarga.setText("");
        tfStok.setStyle("");
        lblErrorStok.setText("");
        cbKategori.setStyle("");
        lblErrorKategori.setText("");
        dpTanggalMasuk.setStyle("");
        lblErrorTanggal.setText("");
        tfKhusus.setStyle("");
        lblErrorKhusus.setText("");
    }

    private void resetFormMenu() {
        bersihkanErrorMenu();
        tfNamaMenu.clear();
        tfHarga.clear();
        tfStok.clear();
        tfKhusus.clear();
        taCatatan.clear();
        cbKategori.getSelectionModel().clearSelection();
        dpTanggalMasuk.setValue(LocalDate.now());
        chkTersedia.setSelected(true);
    }

    private void bersihkanErrorPelanggan() {
        tfIdPelanggan.setStyle("");
        lblErrorIdPelanggan.setText("");
        tfNamaPelanggan.setStyle("");
        lblErrorNamaPelanggan.setText("");
        tfEmailPelanggan.setStyle("");
        lblErrorEmailPelanggan.setText("");
        lblErrorSetuju.setText("");
    }

    private void resetFormPelanggan() {
        bersihkanErrorPelanggan();
        tfIdPelanggan.clear();
        tfNamaPelanggan.clear();
        tfEmailPelanggan.clear();
        chkSetujuAturan.setSelected(false);
    }
}
