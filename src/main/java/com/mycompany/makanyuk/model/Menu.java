/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.makanyuk.model;

/**
 *
 * @author JENY SARAH C SILABAN
 */
// [PBO - Abstraction & Encapsulation]: Kelas dasar menu; atribut private + validasi getter/setter, method abstrak/umum diwariskan ke jenis menu.
import java.io.Serializable;
import java.time.LocalDate;

public abstract class Menu implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String nama;
    private double harga;
    private int stok;
    protected String kategori = "Umum";
    protected LocalDate tanggalMasuk;
    protected String sinopsis = "-";
    protected boolean tersedia = true;

    public static int totalMenuDibuat = 0;

    public Menu(String nama, double harga, int stok) throws Exception {
        if (harga < 0) {
            throw new Exception("Harga tidak boleh bernilai negatif!");
        }
        if (stok < 0) {
            throw new Exception("Stok tidak boleh bernilai negatif!");
        }
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
        totalMenuDibuat++;
    }

    public String getNama() {
        return this.nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public double getHarga() {
        return this.harga;
    }

    public void setHarga(double harga) {
        if (harga >= 0) {
            this.harga = harga;
        } else {
            this.harga = 0;
        }
    }

    public int getStok() {
        return this.stok;
    }

    public void setStok(int stok) {
        if (stok >= 0) {
            this.stok = stok;
        } else {
            this.stok = 0;
        }
    }
    public String getKategori() {
    return (kategori == null) ? "Umum" : kategori;
    }

    public void setKategori(String kategori) {
    this.kategori = kategori;
    }

    public LocalDate getTanggalMasuk() {
    return tanggalMasuk;
    }

    public void setTanggalMasuk(LocalDate tanggalMasuk) {
    this.tanggalMasuk = tanggalMasuk;
    }

    public String getSinopsis() {
    return (sinopsis == null || sinopsis.isBlank()) ? "-" : sinopsis;
    }

    public void setSinopsis(String sinopsis) {
    this.sinopsis = sinopsis;
    }

    public boolean isTersedia() {
    return tersedia;
    }

    public void setTersedia(boolean tersedia) {
    this.tersedia = tersedia;
    }

    public void tampilkanInfo() {
        System.out.printf("Menu: %-15s | Harga: Rp %,10.0f | Stok: %d%n", 
                this.nama, this.harga, this.stok);
    }
    
    public String getInfoTeks() {
        return String.format("Menu: %-15s | Harga: Rp %,10.0f | Stok: %d",
                this.nama, this.harga, this.stok);
    
    }
    public String getDetailLengkap() {
    String tgl = (tanggalMasuk != null) ? tanggalMasuk.toString() : "-";
    String status = tersedia ? "Tersedia dipesan" : "Tidak tersedia";
    return getInfoTeks()
            + "\nKategori     : " + getKategori()
            + "\nTanggal Masuk: " + tgl
            + "\nStatus       : " + status
            + "\nCatatan      : " + getSinopsis();
    }
    
    public void caraPenyajian() {
        System.out.println("Disajikan secara standar oleh restoran.");
    }
}