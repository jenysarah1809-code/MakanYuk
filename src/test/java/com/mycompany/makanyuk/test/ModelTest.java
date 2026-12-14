package com.mycompany.makanyuk.test;

import com.mycompany.makanyuk.model.Makanan;
import com.mycompany.makanyuk.model.Menu;
import com.mycompany.makanyuk.model.Pelanggan;
import com.mycompany.makanyuk.model.Restoran;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Pengujian unit dan integrasi lapisan Model MakanYuk tanpa GUI JavaFX.
 * Jalankan dengan opsi VM: -ea (Enable Assertions).
 */
public class ModelTest {

    public static void main(String[] args) {
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST MAKANYUK ===");

        // TC-01 (Positive): Pembuatan objek Makanan valid
        // [Unit/Integration Testing & Debugging]: Menguji skenario positif, negatif, enkapsulasi, dan File I/O langsung di Model (jalankan dengan opsi VM -ea).
        try {
            Makanan m = new Makanan("Nasi Goreng", 25000, 10, "Level 2");
            assert m != null : "Objek Makanan tidak boleh null";
            System.out.println("[PASS] TC-01: Pembuatan objek Makanan valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-01: " + e.getMessage());
        }

        // TC-02 (Negative): Menolak harga negatif
        try {
            new Makanan("Mie Error", -5000, 5, "Level 1");
            System.out.println("[FAIL] TC-02: Seharusnya melempar exception untuk harga negatif.");
        } catch (Exception e) {
            System.out.println("[PASS] TC-02: Harga negatif ditolak.");
        }

        // TC-03 (Encapsulation): Daftar menu read-only
        try {
            Restoran model = new Restoran("Uji Enkapsulasi");
            model.tambahMenu(new Makanan("Ayam Geprek", 20000, 8, "Level 3"));
            List<Menu> readOnly = model.getDaftarMenu();
            readOnly.clear();
            System.out.println("[FAIL] TC-03: Seharusnya melempar UnsupportedOperationException.");
        } catch (UnsupportedOperationException e) {
            System.out.println("[PASS] TC-03: Enkapsulasi unmodifiableList valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-03: " + e.getMessage());
        }

        // TC-04 (Negative): Duplikasi ID Pelanggan
        try {
            Restoran model = new Restoran("Uji Pelanggan");
            model.tambahPelanggan(new Pelanggan("P001", "Jeny", "jeny@unila.ac.id"));
            model.tambahPelanggan(new Pelanggan("P001", "Duplikat", "dup@unila.ac.id"));
            System.out.println("[FAIL] TC-04: Seharusnya menolak duplikasi ID.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-04: Duplikasi ID Pelanggan ditolak.");
        }

        // TC-05 (Integration): Persistensi File I/O (.dat dan log.txt)
        try {
            Restoran modelSimpan = new Restoran("Uji I/O");
            modelSimpan.tambahMenu(new Makanan("Nasi Uduk", 18000, 10, "Level 1"));
            modelSimpan.tambahPelanggan(new Pelanggan("P099", "Tester", "tester@unila.ac.id"));
            modelSimpan.prosesPesanan("P099", 0, LocalDate.now());
            modelSimpan.simpanDataKeFile();

            Restoran modelMuat = new Restoran("Uji I/O");
            modelMuat.muatDataDariFile();

            assert modelMuat.getDaftarMenu().size() >= 1 : "Menu gagal dimuat";
            assert modelMuat.getDaftarPelanggan().size() >= 1 : "Pelanggan gagal dimuat";
            System.out.println("[PASS] TC-05: Integrasi File I/O berhasil.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-05: " + e.getMessage());
        } finally {
            new File("data_makanyuk.dat").delete();
            new File("log_transaksi.txt").delete();
        }
    }
}