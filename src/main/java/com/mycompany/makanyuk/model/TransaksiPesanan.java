package com.mycompany.makanyuk.model;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Mencatat transaksi pesanan ke berkas log teks.
 *
 * @author Jeny Sarah Chantika Silaban
 * @version 2.0
 */
// [File I/O]: Menulis riwayat transaksi pesanan ke berkas teks (.txt) secara append memakai try-with-resources.
public class TransaksiPesanan {

    /**
     * Mencatat transaksi pesanan ke berkas log tertentu.
     *
     * @param namaPelanggan nama pelanggan
     * @param idPelanggan ID pelanggan
     * @param namaMenu nama menu yang dipesan
     * @param hargaMenu harga menu
     * @param tanggalPesan tanggal pesanan
     * @param pathLog jalur berkas log tujuan
     * @throws IOException jika gagal menulis ke berkas log
     */
    public static void catatTransaksi(String namaPelanggan, String idPelanggan,
                                      String namaMenu, double hargaMenu,
                                      LocalDate tanggalPesan, String pathLog) throws IOException {
        String targetLog = (pathLog == null || pathLog.isBlank()) ? "log_transaksi.txt" : pathLog;
        String barisLog = String.format("[%s] Pelanggan: %s (%s) | Menu: %s | Harga: Rp%.0f%n",
                tanggalPesan, namaPelanggan, idPelanggan, namaMenu, hargaMenu);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(targetLog, true))) {
            bw.write(barisLog);
        }
    }
}