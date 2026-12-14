package com.mycompany.makanyuk.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

/**
 * Mengelola koleksi menu, data pelanggan, aturan bisnis restoran, transaksi
 * pesanan, serta penyimpanan data persisten berbasis File I/O (.dat dan .txt).
 *
 * @author Jeny Sarah Chantika Silaban
 * @version 2.0
 */

public class Restoran implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Nama berkas database serialisasi bawaan. */
    public static final String DEFAULT_FILE_DATABASE = "data_makanyuk.dat";

    /** Nama berkas log transaksi bawaan. */
    public static final String DEFAULT_FILE_LOG = "log_transaksi.txt";

    /** Batas minimal panjang karakter nama restoran. */
    public static final int PANJANG_MINIMAL_NAMA = 3;

    private String namaRestoran;
    private final String fileDatabase;
    private final String fileLog;
    private ArrayList<Menu> daftarMenu;
    private HashMap<String, Pelanggan> dataPelanggan;

    /**
     * Membuat objek Restoran dengan berkas database dan log bawaan.
     *
     * @param namaRestoran nama restoran
     */
    public Restoran(String namaRestoran) {
        this(namaRestoran, DEFAULT_FILE_DATABASE, DEFAULT_FILE_LOG);
    }

    /**
     * Membuat objek Restoran dengan jalur berkas penyimpanan khusus.
     *
     * @param namaRestoran nama restoran
     * @param fileDatabase jalur berkas penyimpanan objek (.dat)
     * @param fileLog jalur berkas catatan log transaksi (.txt)
     */
    public Restoran(String namaRestoran, String fileDatabase, String fileLog) {
        setNamaRestoran(namaRestoran);
        this.fileDatabase = (fileDatabase == null || fileDatabase.isBlank())
                ? DEFAULT_FILE_DATABASE : fileDatabase;
        this.fileLog = (fileLog == null || fileLog.isBlank())
                ? DEFAULT_FILE_LOG : fileLog;
        this.daftarMenu = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    /**
     * Mengambil nama restoran.
     *
     * @return nama restoran
     */
    // [Collections & Encapsulation]: ArrayList/HashMap menyimpan menu & pelanggan; dikembalikan sebagai unmodifiableList agar tidak diubah langsung dari luar.
    public String getNamaRestoran() {
        return namaRestoran;
    }

    /**
     * Memperbarui nama restoran setelah memvalidasi panjang minimal.
     *
     * @param namaRestoran nama baru restoran
     * @throws IllegalArgumentException jika nama kosong atau terlalu pendek
     */
    public void setNamaRestoran(String namaRestoran) {
        if (namaRestoran == null || namaRestoran.trim().length() < PANJANG_MINIMAL_NAMA) {
            throw new IllegalArgumentException(
                    "Nama restoran minimal terdiri dari " + PANJANG_MINIMAL_NAMA + " karakter.");
        }
        this.namaRestoran = namaRestoran.trim();
    }

    /**
     * Mengembalikan daftar menu bersifat read-only untuk menjaga enkapsulasi.
     *
     * @return list menu read-only
     */
    public List<Menu> getDaftarMenu() {
        return Collections.unmodifiableList(daftarMenu);
    }

    /**
     * Mengembalikan daftar pelanggan bersifat read-only untuk menjaga enkapsulasi.
     *
     * @return list pelanggan read-only
     */
    public List<Pelanggan> getDaftarPelanggan() {
        return Collections.unmodifiableList(new ArrayList<>(dataPelanggan.values()));
    }

    /**
     * Mengambil jumlah menu yang tersimpan.
     *
     * @return jumlah menu
     */
    public int getJumlahMenu() {
        return daftarMenu.size();
    }

    /**
     * Mengambil jumlah pelanggan terdaftar.
     *
     * @return jumlah pelanggan
     */
    public int getJumlahPelanggan() {
        return dataPelanggan.size();
    }

    /**
     * Menambahkan menu baru ke restoran.
     *
     * @param menuBaru objek menu baru
     * @throws IllegalArgumentException jika menuBaru bernilai null
     */
    public void tambahMenu(Menu menuBaru) {
        if (menuBaru == null) {
            throw new IllegalArgumentException("Objek menu tidak boleh null.");
        }
        daftarMenu.add(menuBaru);
    }

    /**
     * Menghapus menu berdasarkan indeks.
     *
     * @param index indeks menu pada daftar
     * @throws IndexOutOfBoundsException jika indeks tidak valid
     */
    public void hapusMenu(int index) {
        if (index < 0 || index >= daftarMenu.size()) {
            throw new IndexOutOfBoundsException("Indeks menu tidak valid.");
        }
        daftarMenu.remove(index);
    }

    /**
     * Mendaftarkan pelanggan baru dan menolak duplikasi ID pelanggan.
     *
     * @param pelangganBaru objek pelanggan baru
     * @throws IllegalArgumentException jika pelanggan null atau ID sudah terdaftar
     */
    public void tambahPelanggan(Pelanggan pelangganBaru) {
        if (pelangganBaru == null) {
            throw new IllegalArgumentException("Data pelanggan tidak boleh null.");
        }
        String id = pelangganBaru.getIdPelanggan();
        if (dataPelanggan.containsKey(id)) {
            throw new IllegalArgumentException("ID Pelanggan \"" + id + "\" sudah terdaftar.");
        }
        dataPelanggan.put(id, pelangganBaru);
    }

    /**
     * Memproses pesanan pelanggan untuk menu pada indeks tertentu, mengurangi
     * stok jika tersedia, dan mencatat transaksi ke berkas log.
     *
     * @param idPelanggan ID pelanggan terdaftar
     * @param indexMenu indeks menu yang dipesan
     * @param tanggalPesan tanggal transaksi pesanan
     * @throws IOException jika gagal menulis ke berkas log
     * @throws IllegalArgumentException jika input kosong atau pelanggan tidak terdaftar
     * @throws IllegalStateException jika menu tidak tersedia atau stok habis
     */
    // [Abstraction, Exception & Serialization]: Mengatur aturan bisnis/stok, melempar exception saat melanggar aturan, dan menyimpan/memuat objek ke berkas .dat.
    public void prosesPesanan(String idPelanggan, int indexMenu, LocalDate tanggalPesan)
            throws IOException {
        if (idPelanggan == null || idPelanggan.isBlank() || tanggalPesan == null) {
            throw new IllegalArgumentException("ID pelanggan dan tanggal pesan wajib diisi.");
        }
        if (indexMenu < 0 || indexMenu >= daftarMenu.size()) {
            throw new IndexOutOfBoundsException("Indeks menu tidak valid.");
        }

        Pelanggan pelanggan = dataPelanggan.get(idPelanggan.trim());
        if (pelanggan == null) {
            throw new IllegalArgumentException(
                    "ID Pelanggan \"" + idPelanggan.trim() + "\" belum terdaftar.");
        }

        Menu menuTerpilih = daftarMenu.get(indexMenu);
        if (!menuTerpilih.isTersedia() || menuTerpilih.getStok() <= 0) {
            throw new IllegalStateException(
                    "Menu \"" + menuTerpilih.getNama() + "\" sedang tidak tersedia atau stok habis.");
        }

        menuTerpilih.setStok(menuTerpilih.getStok() - 1);
        TransaksiPesanan.catatTransaksi(
                pelanggan.getNama(),
                pelanggan.getIdPelanggan(),
                menuTerpilih.getNama(),
                menuTerpilih.getHarga(),
                tanggalPesan,
                fileLog
        );
    }

    /**
     * Menyimpan data restoran, daftar menu, dan data pelanggan ke berkas .dat.
     *
     * @throws IOException jika terjadi kesalahan saat menulis berkas
     */
    // [Abstraction, Exception & Serialization]: Mengatur aturan bisnis/stok, melempar exception saat melanggar aturan, dan menyimpan/memuat objek ke berkas .dat.
    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileDatabase))) {
            oos.writeObject(namaRestoran);
            oos.writeObject(daftarMenu);
            oos.writeObject(dataPelanggan);
        }
    }

    /**
     * Memuat data restoran, daftar menu, dan data pelanggan dari berkas .dat.
     *
     * @throws IOException jika terjadi kesalahan saat membaca berkas
     * @throws ClassNotFoundException jika definisi kelas saat deserialisasi tidak ditemukan
     */
    @SuppressWarnings("unchecked")
    // [Abstraction, Exception & Serialization]: Mengatur aturan bisnis/stok, melempar exception saat melanggar aturan, dan menyimpan/memuat objek ke berkas .dat.
    public void muatDataDariFile() throws IOException, ClassNotFoundException {
        File fileDb = new File(fileDatabase);
        if (!fileDb.exists()) {
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileDb))) {
            Object objNama = ois.readObject();
            Object objMenu = ois.readObject();
            Object objPelanggan = ois.readObject();

            if (objNama instanceof String) {
                this.namaRestoran = (String) objNama;
            }
            if (objMenu instanceof ArrayList<?>) {
                this.daftarMenu = (ArrayList<Menu>) objMenu;
            }
            if (objPelanggan instanceof HashMap<?, ?>) {
                this.dataPelanggan = (HashMap<String, Pelanggan>) objPelanggan;
            }
        }
    }

    /**
     * Membaca isi berkas log transaksi teks.
     *
     * @return teks isi berkas log transaksi
     */
    public String bacaLogTransaksiTeks() {
        File berkasLog = new File(fileLog);
        if (!berkasLog.exists()) {
            return "Belum ada catatan transaksi pada " + fileLog + ".";
        }

        StringBuilder sb = new StringBuilder();
        try (Scanner scanner = new Scanner(berkasLog)) {
            while (scanner.hasNextLine()) {
                sb.append(scanner.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca berkas log: " + e.getMessage();
        }
        return sb.toString();
    }
}