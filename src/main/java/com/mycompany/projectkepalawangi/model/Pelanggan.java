package com.mycompany.projectkepalawangi.model;

import java.io.Serializable;

/**
 * Entitas pelanggan yang menyimpan identitas dan validasi format ID, nama, serta email.
 *
 * @author Tim ProjectKepalaWangi
 * @version 2.0
 */
public class Pelanggan implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String POLA_ID_PELANGGAN = "P\\d{3}";
    public static final String POLA_EMAIL = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    private static final int PANJANG_MINIMAL_NAMA = 3;

    private final String idPelanggan;
    private final String nama;
    private final String email;

    public Pelanggan(String idPelanggan, String nama) {
        validasiIdDanNama(idPelanggan, nama);
        this.idPelanggan = idPelanggan.trim();
        this.nama = nama.trim();
        this.email = "-";
    }

    public Pelanggan(String idPelanggan, String nama, String email) {
        validasiIdDanNama(idPelanggan, nama);
        if (email == null || !email.trim().matches(POLA_EMAIL)) {
            throw new IllegalArgumentException("Format email tidak valid (contoh: nama@email.com).");
        }
        this.idPelanggan = idPelanggan.trim();
        this.nama = nama.trim();
        this.email = email.trim();
    }

    private void validasiIdDanNama(String idPelanggan, String nama) {
        if (idPelanggan == null || !idPelanggan.trim().matches(POLA_ID_PELANGGAN)) {
            throw new IllegalArgumentException("Format ID pelanggan harus 'P' diikuti 3 digit angka (contoh: P003).");
        }
        if (nama == null || nama.trim().length() < PANJANG_MINIMAL_NAMA) {
            throw new IllegalArgumentException("Nama pelanggan minimal " + PANJANG_MINIMAL_NAMA + " karakter.");
        }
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