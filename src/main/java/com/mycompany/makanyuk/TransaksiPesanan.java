/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.makanyuk;

/**
 *
 * @author JENY SARAH C SILABAN
 */
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class TransaksiPesanan {

    public static void prosesPesanan(Pelanggan pelanggan, Menu menu) {
        prosesPesanan(pelanggan, menu, LocalDate.now());
    }

    public static void prosesPesanan(Pelanggan pelanggan, Menu menu, LocalDate tanggalPesan) {
        String hasil = prosesPesananGUI(pelanggan, menu, tanggalPesan);
        System.out.println(hasil);
    }

    public static String prosesPesananGUI(Pelanggan pelanggan, Menu menu, LocalDate tanggalPesan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Data pelanggan tidak boleh kosong.");
        }
        if (menu == null) {
            throw new IllegalArgumentException("Data menu tidak boleh kosong.");
        }
        LocalDate tgl = (tanggalPesan != null) ? tanggalPesan : LocalDate.now();

        StringBuilder struk = new StringBuilder();
        struk.append("Pelanggan: ").append(pelanggan.getNama()).append(" (").append(pelanggan.getIdPelanggan()).append(")\n");
        struk.append("Menu     : ").append(menu.getNama()).append("\n");
        struk.append("Tanggal  : ").append(tgl).append("\n");
        struk.append("Status   : Pesanan berhasil dicatat.\n");

        if (menu instanceof BisaDibungkus) {
            ((BisaDibungkus) menu).cetakLabelPacking();
            struk.append("Catatan  : Mendukung kemasan bungkus (BisaDibungkus).");
        } else {
            struk.append("Catatan  : Disajikan di tempat / tanpa kemasan khusus.");
        }

        try (FileWriter pipaTulis = new FileWriter("log_transaksi.txt", true)) {
            String log = "[" + tgl + "] Pelanggan: " + pelanggan.getNama()
                    + " (" + pelanggan.getIdPelanggan() + ") | Menu: " + menu.getNama()
                    + " | Harga: Rp " + menu.getHarga() + "\n";
            pipaTulis.write(log);
        } catch (IOException e) {
            struk.append("\n[Peringatan Log] Gagal menulis log_transaksi.txt: ").append(e.getMessage());
        }

        return struk.toString();
    }
}