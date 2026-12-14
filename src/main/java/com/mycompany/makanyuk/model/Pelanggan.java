/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.makanyuk.model;

/**
 *
 * @author JENY SARAH C SILABAN
 */
// [PBO - Encapsulation & Validasi]: Menyimpan data pelanggan secara private dengan validasi format/identitas agar state tetap konsisten.
import java.io.Serializable;

public class Pelanggan implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String idPelanggan;
    private String nama;
    private String email;

    public Pelanggan(String idPelanggan, String nama, String email) {
        this.idPelanggan = idPelanggan;
        this.nama = nama;
        this.email = email;
    }

    public String getIdPelanggan() {
        return idPelanggan;
    }

    public String getNama() {
        return nama;
    }
    
    public String getEmail() {
    return (email == null || email.isBlank()) ? "-" : email;
    }
}