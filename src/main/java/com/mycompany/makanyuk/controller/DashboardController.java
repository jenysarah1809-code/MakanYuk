package com.mycompany.makanyuk.controller;

import com.mycompany.makanyuk.model.Dessert;
import com.mycompany.makanyuk.model.Makanan;
import com.mycompany.makanyuk.model.Menu;
import com.mycompany.makanyuk.model.Minuman;
import com.mycompany.makanyuk.model.Pelanggan;
import com.mycompany.makanyuk.model.Restoran;
import com.mycompany.makanyuk.view.DialogHelper;
import java.io.IOException;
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

    private static final String STYLE_ERROR_BORDER = "-fx-border-color: #8E1523; -fx-border-width: 1.5;";
    private static final String STYLE_INPUT_NORMAL = "-fx-background-color: white;";
    private static final int PANJANG_MINIMAL_TEKS = 3;
    private static final List<String> DAFTAR_KATEGORI = List.of(
            "Makanan Utama", "Minuman Segar", "Dessert & Manis", "Paket Hemat", "Lainnya"
    );
    private static final List<Integer> PILIHAN_DISKON = List.of(5, 10, 15, 20, 25);
    private static final String REGEX_EMAIL = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";

    private Restoran restoranAktif;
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
        cbKategori.getItems().setAll(DAFTAR_KATEGORI);
        LocalDate hariIni = LocalDate.now();
        dpTanggalMasuk.setValue(hariIni);
        dpTanggalPesan.setValue(hariIni);
        sesuaikanFieldKhusus();
    }

    public void initData(Restoran restoran, String namaPetugas, Runnable onLogout) {
        this.restoranAktif = restoran;
        this.onLogoutCallback = onLogout;
        lblJudulResto.setText(restoranAktif.getNamaRestoran().toUpperCase());
        lblPetugasAktif.setText("Petugas: " + namaPetugas);
        refreshSemuaTampilan();
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        sesuaikanFieldKhusus();
    }

    @FXML
    private void handleAksiMenu(ActionEvent event) {
        Object sumber = event.getSource();
        if (sumber instanceof Button) {
            Button btn = (Button) sumber;
            if ("btnTambahMenu".equals(btn.getId())) {
                prosesTambahMenu();
            } else if ("btnResetMenu".equals(btn.getId())) {
                resetFormMenu();
                lblStatusBar.setText("Form menu dibersihkan.");
            }
        }
    }

    @FXML
    private void handleKeyFormMenu(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahMenu();
        }
    }

    private void prosesTambahMenu() {
        if (!validasiFormMenu()) {
            return;
        }
        try {
            Menu menuBaru = buatMenuDariForm();
            restoranAktif.tambahMenu(menuBaru);
            resetFormMenu();
            refreshSemuaTampilan();
            lblStatusBar.setText("Menu \"" + menuBaru.getNama() + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Menu Berhasil Ditambahkan",
                    "Data menu tersimpan ke " + restoranAktif.getNamaRestoran() + ".");
        } catch (NumberFormatException e) {
            setErrorField(tfHarga, lblErrorHarga, "Harga dan stok harus berupa angka bulat.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Format Angka Salah",
                    "Input Numerik Tidak Valid",
                    "Pastikan harga, stok, atau atribut numerik diisi angka bulat yang benar.");
        } catch (Exception e) {
            setErrorField(tfNamaMenu, lblErrorNama, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar",
                    "Data Menu Tidak Valid", e.getMessage());
        }
    }

    private boolean validasiFormMenu() {
        bersihkanErrorMenu();
        boolean valid = true;

        String nama = tfNamaMenu.getText().trim();
        if (nama.isEmpty()) {
            setErrorField(tfNamaMenu, lblErrorNama, "Nama menu wajib diisi.");
            valid = false;
        } else if (nama.length() < PANJANG_MINIMAL_TEKS) {
            setErrorField(tfNamaMenu, lblErrorNama,
                    "Nama menu minimal " + PANJANG_MINIMAL_TEKS + " karakter.");
            valid = false;
        }

        if (tfHarga.getText().trim().isEmpty()) {
            setErrorField(tfHarga, lblErrorHarga, "Harga wajib diisi.");
            valid = false;
        }

        if (tfStok.getText().trim().isEmpty()) {
            setErrorField(tfStok, lblErrorStok, "Stok wajib diisi.");
            valid = false;
        }

        if (cbKategori.getValue() == null || cbKategori.getValue().isBlank()) {
            cbKategori.setStyle(STYLE_ERROR_BORDER);
            lblErrorKategori.setText("Pilih kategori terlebih dahulu.");
            valid = false;
        }

        LocalDate tanggalMasuk = dpTanggalMasuk.getValue();
        if (tanggalMasuk == null) {
            dpTanggalMasuk.setStyle(STYLE_ERROR_BORDER);
            lblErrorTanggal.setText("Tanggal masuk wajib dipilih.");
            valid = false;
        } else if (tanggalMasuk.isAfter(LocalDate.now())) {
            dpTanggalMasuk.setStyle(STYLE_ERROR_BORDER);
            lblErrorTanggal.setText("Tanggal masuk tidak boleh melebihi hari ini.");
            valid = false;
        }

        if (tfKhusus.getText().trim().isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Kolom atribut khusus wajib diisi.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Menu Belum Lengkap",
                    "Periksa kembali kolom yang memiliki pesan error.");
        }
        return valid;
    }

    private Menu buatMenuDariForm() throws Exception {
        String nama = tfNamaMenu.getText().trim();
        double harga = Double.parseDouble(tfHarga.getText().trim());
        int stok = Integer.parseInt(tfStok.getText().trim());
        String khusus = tfKhusus.getText().trim();

        if (rbMinuman.isSelected()) {
            return new Minuman(nama, harga, stok, khusus);
        } else if (rbDessert.isSelected()) {
            return new Dessert(nama, harga, stok, khusus);
        } else {
            return new Makanan(nama, harga, stok, khusus);
        }
    }

    // [MVC - Controller & Exception Handling]: Menghubungkan event FXML ke Model, memvalidasi input form, dan menangani exception dengan alert UI.
    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListMenu(tfCariMenu.getText());
        lblStatusBar.setText("Pencarian: \"" + tfCariMenu.getText() + "\"");
    }

    @FXML
    private void handleKlikDaftarMenu(MouseEvent event) {
        int idxList = lvMenu.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            return;
        }

        Menu terpilih = restoranAktif.getDaftarMenu().get(indeksTampil.get(idxList));
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Menu",
                    terpilih.getNama(), terpilih.getInfoTeks());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Info cepat '%s' di posisi (%.0f, %.0f) — Harga: Rp%.0f | Stok: %d",
                    terpilih.getNama(), event.getX(), event.getY(),
                    terpilih.getHarga(), terpilih.getStok()));
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Menu (Exact)", "Pencarian Nama Menu Persis",
                "Masukkan nama menu lengkap:", "");

        hasil.ifPresent(kataKunci -> {
            String cari = kataKunci.trim();
            if (cari.isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong",
                        "Nama menu pencarian tidak boleh kosong.");
                return;
            }
            for (Menu m : restoranAktif.getDaftarMenu()) {
                if (m.getNama() != null && m.getNama().equalsIgnoreCase(cari)) {
                    DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Menu Ditemukan",
                            m.getNama(), m.getInfoTeks());
                    return;
                }
            }
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan",
                    "Pencarian Tidak Cocok",
                    "Menu \"" + cari + "\" tidak ditemukan.");
        });
    }

    @FXML
    private void handlePilihDiskon(ActionEvent event) {
        int idxList = lvMenu.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih satu menu pada daftar terlebih dahulu.");
            return;
        }

        Menu terpilih = restoranAktif.getDaftarMenu().get(indeksTampil.get(idxList));
        Optional<Integer> diskonDipilih = DialogHelper.tampilkanPilihan(
                "Simulasi Diskon Menu", "Diskon untuk: " + terpilih.getNama(),
                "Pilih persentase diskon (%):", 10, PILIHAN_DISKON);

        diskonDipilih.ifPresent(persen -> {
            double hargaAkhir = terpilih.getHarga() * (100 - persen) / 100.0;
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Hasil Simulasi Diskon",
                    terpilih.getNama() + " (Diskon " + persen + "%)",
                    String.format("Harga Awal : Rp%.0f%nHarga Diskon: Rp%.0f",
                            terpilih.getHarga(), hargaAkhir));
        });
    }

    @FXML
    private void handleHapusMenu(ActionEvent event) {
        int idxList = lvMenu.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih menu yang ingin dihapus terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        Menu target = restoranAktif.getDaftarMenu().get(idxAsli);
        boolean konfirmasi = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Hapus", "Hapus Menu: " + target.getNama(),
                "Apakah Anda yakin ingin menghapus menu ini dari daftar?");

        if (konfirmasi) {
            restoranAktif.hapusMenu(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Menu \"" + target.getNama() + "\" dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus",
                    "Menu berhasil dihapus dari daftar.");
        }
    }

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        Object sumber = event.getSource();
        if (sumber instanceof Button) {
            Button btn = (Button) sumber;
            if ("btnResetPelanggan".equals(btn.getId())) {
                resetFormPelanggan();
                return;
            }
        }
        prosesDaftarPelanggan();
    }

    private void prosesDaftarPelanggan() {
        if (!validasiFormPelanggan()) {
            return;
        }

        String id = tfIdPelanggan.getText().trim();
        String nama = tfNamaPelanggan.getText().trim();
        String email = tfEmailPelanggan.getText().trim();

        try {
            restoranAktif.tambahPelanggan(new Pelanggan(id, nama, email));
            resetFormPelanggan();
            refreshSemuaTampilan();
            lblStatusBar.setText("Pelanggan terdaftar: " + nama + " (" + id + ")");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Registrasi Berhasil",
                    "Pelanggan Baru Terdaftar",
                    "Pelanggan " + nama + " berhasil ditambahkan.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Registrasi Ditolak",
                    "Validasi Pelanggan Gagal", e.getMessage());
        }
    }

    private boolean validasiFormPelanggan() {
        bersihkanErrorPelanggan();
        boolean valid = true;

        String id = tfIdPelanggan.getText().trim();
        String nama = tfNamaPelanggan.getText().trim();
        String email = tfEmailPelanggan.getText().trim();

        if (id.isEmpty()) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID pelanggan wajib diisi.");
            valid = false;
        } else if (id.length() < PANJANG_MINIMAL_TEKS) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan,
                    "ID pelanggan minimal " + PANJANG_MINIMAL_TEKS + " karakter.");
            valid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama pelanggan wajib diisi.");
            valid = false;
        } else if (nama.length() < PANJANG_MINIMAL_TEKS) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan,
                    "Nama minimal " + PANJANG_MINIMAL_TEKS + " karakter.");
            valid = false;
        }

        if (email.isEmpty() || !email.matches(REGEX_EMAIL)) {
            setErrorField(tfEmailPelanggan, lblErrorEmailPelanggan,
                    "Format email tidak valid (contoh: nama@email.com).");
            valid = false;
        }

        if (!chkSetujuAturan.isSelected()) {
            lblErrorSetuju.setText("Centang persetujuan ketentuan pemesanan terlebih dahulu.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Pelanggan Belum Sesuai",
                    "Periksa kembali kolom ID, nama, email, dan persetujuan.");
        }
        return valid;
    }

    @FXML
    private void handleProsesPesanan(ActionEvent event) {
        String idPelanggan = tfIdPinjam.getText().trim();
        int idxMenu = cbPilihMenu.getSelectionModel().getSelectedIndex();
        LocalDate tanggalPesan = dpTanggalPesan.getValue();

        if (idPelanggan.isEmpty() || idxMenu < 0 || tanggalPesan == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Belum Lengkap",
                    "Lengkapi ID pelanggan, pilihan menu, dan tanggal pesan.");
            return;
        }

        try {
            restoranAktif.prosesPesanan(idPelanggan, idxMenu, tanggalPesan);
            refreshSemuaTampilan();
            lblStatusBar.setText("Pesanan diproses untuk ID: " + idPelanggan);
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pesanan Berhasil",
                    "Transaksi Tercatat",
                    "Pesanan untuk ID " + idPelanggan + " berhasil diproses.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Pesanan Ditolak",
                    "Aturan Transaksi Tidak Terpenuhi", e.getMessage());
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menulis Log",
                    "Kesalahan File I/O saat mencatat log transaksi: " + e.getMessage());
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogTransaksi.setText(restoranAktif.bacaLogTransaksiTeks());
        lblStatusBar.setText("Riwayat log transaksi dimuat ulang.");
    }

    @FXML
    private void handleUbahNamaResto(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Restoran", "Perbarui Identitas Restoran",
                "Masukkan nama restoran baru:", restoranAktif.getNamaRestoran());

        hasil.ifPresent(namaBaru -> {
            try {
                restoranAktif.setNamaRestoran(namaBaru);
                lblJudulResto.setText(restoranAktif.getNamaRestoran().toUpperCase());
                lblStatusBar.setText("Nama restoran diubah menjadi: " + restoranAktif.getNamaRestoran());
            } catch (IllegalArgumentException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Tidak Valid",
                        "Gagal Mengubah Nama", e.getMessage());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        try {
            restoranAktif.simpanDataKeFile();
            lblStatusBar.setText("Data berhasil disimpan ke berkas .dat");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                    "Data Persisten Tersimpan",
                    "Data menu dan pelanggan telah disimpan ke berkas .dat.");
        } catch (IOException e) {
            lblStatusBar.setText("Gagal menyimpan data: " + e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                    "Kesalahan File I/O saat menyimpan data: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman login. Lanjutkan?");

        if (setuju && onLogoutCallback != null) {
            try {
                restoranAktif.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Peringatan Simpan Data",
                        "Gagal menyimpan otomatis saat logout: " + e.getMessage());
            }
            onLogoutCallback.run();
        }
    }

    private void sesuaikanFieldKhusus() {
        if (rbMinuman.isSelected()) {
            lblKhusus.setText("Ukuran / Penyajian:");
            tfKhusus.setPromptText("Contoh: Large / Es");
        } else if (rbDessert.isSelected()) {
            lblKhusus.setText("Varian Rasa:");
            tfKhusus.setPromptText("Contoh: Coklat / Matcha");
        } else {
            lblKhusus.setText("Level Pedas:");
            tfKhusus.setPromptText("Contoh: Level 2");
        }
        lblErrorKhusus.setText("");
        tfKhusus.setStyle(STYLE_INPUT_NORMAL);
    }

    private void refreshSemuaTampilan() {
        muatListMenu(tfCariMenu.getText());

        lvPelanggan.getItems().clear();
        for (Pelanggan p : restoranAktif.getDaftarPelanggan()) {
            lvPelanggan.getItems().add(p.getIdPelanggan() + " - " + p.getNama() + " (" + p.getEmail() + ")");
        }

        cbPilihMenu.getItems().clear();
        for (Menu m : restoranAktif.getDaftarMenu()) {
            cbPilihMenu.getItems().add(m.getNama());
        }

        taLogTransaksi.setText(restoranAktif.bacaLogTransaksiTeks());
        lblStatistik.setText("Menu: " + restoranAktif.getJumlahMenu()
                + " | Pelanggan: " + restoranAktif.getJumlahPelanggan());
    }

    private void muatListMenu(String kataKunci) {
        lvMenu.getItems().clear();
        indeksTampil.clear();

        String filter = (kataKunci == null) ? "" : kataKunci.trim().toLowerCase();
        List<Menu> semuaMenu = restoranAktif.getDaftarMenu();

        for (int i = 0; i < semuaMenu.size(); i++) {
            Menu m = semuaMenu.get(i);
            String nama = (m.getNama() == null) ? "" : m.getNama().toLowerCase();
            if (filter.isEmpty() || nama.contains(filter)) {
                lvMenu.getItems().add((indeksTampil.size() + 1) + ". " + m.getInfoTeks());
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle(STYLE_ERROR_BORDER);
        labelError.setText(pesan);
    }

    private void bersihkanErrorMenu() {
        tfNamaMenu.setStyle(STYLE_INPUT_NORMAL);
        tfHarga.setStyle(STYLE_INPUT_NORMAL);
        tfStok.setStyle(STYLE_INPUT_NORMAL);
        cbKategori.setStyle(STYLE_INPUT_NORMAL);
        dpTanggalMasuk.setStyle(STYLE_INPUT_NORMAL);
        tfKhusus.setStyle(STYLE_INPUT_NORMAL);

        lblErrorNama.setText("");
        lblErrorHarga.setText("");
        lblErrorStok.setText("");
        lblErrorKategori.setText("");
        lblErrorTanggal.setText("");
        lblErrorKhusus.setText("");
    }

    private void resetFormMenu() {
        bersihkanErrorMenu();
        tfNamaMenu.clear();
        tfHarga.clear();
        tfStok.clear();
        cbKategori.setValue(null);
        dpTanggalMasuk.setValue(LocalDate.now());
        tfKhusus.clear();
        taCatatan.clear();
        chkTersedia.setSelected(true);
        rbMakanan.setSelected(true);
        sesuaikanFieldKhusus();
    }

    private void bersihkanErrorPelanggan() {
        tfIdPelanggan.setStyle(STYLE_INPUT_NORMAL);
        tfNamaPelanggan.setStyle(STYLE_INPUT_NORMAL);
        tfEmailPelanggan.setStyle(STYLE_INPUT_NORMAL);

        lblErrorIdPelanggan.setText("");
        lblErrorNamaPelanggan.setText("");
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