package com.mycompany.projectkepalawangi.model;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class LayananCuci implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int ID_MINIMAL = 1;
    public static final int NAMA_MINIMAL_KARAKTER = 3;

    protected int idTransaksi;
    protected String namaPelanggan;
    protected String kategori = "Reguler";
    protected LocalDate tanggalMasuk;
    protected String catatan = "-";
    protected boolean tersedia = true;

    public LayananCuci(int idTransaksi, String namaPelanggan) {
        if (idTransaksi < ID_MINIMAL) {
            throw new IllegalArgumentException("ID transaksi harus lebih besar atau sama dengan " + ID_MINIMAL + ".");
        }
        if (namaPelanggan == null || namaPelanggan.trim().length() < NAMA_MINIMAL_KARAKTER) {
            throw new IllegalArgumentException(
                    "Nama pelanggan minimal terdiri dari " + NAMA_MINIMAL_KARAKTER + " karakter."
            );
        }
        this.idTransaksi = idTransaksi;
        this.namaPelanggan = namaPelanggan.trim();
    }

    public abstract void prosesCuci();

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public String getKategori() {
        return (kategori == null || kategori.isBlank()) ? "Reguler" : kategori;
    }

    public void setKategori(String kategori) {
        if (kategori == null || kategori.isBlank()) {
            throw new IllegalArgumentException("Kategori layanan tidak boleh kosong.");
        }
        this.kategori = kategori.trim();
    }

    public LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(LocalDate tanggalMasuk) {
        this.tanggalMasuk = tanggalMasuk;
    }

    public String getCatatan() {
        return (catatan == null || catatan.isBlank()) ? "-" : catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = (catatan == null) ? "-" : catatan.trim();
    }

    public boolean isTersedia() {
        return tersedia;
    }

    public void setTersedia(boolean tersedia) {
        this.tersedia = tersedia;
    }

    public String getInfoTeks() {
        return String.format("ID: %d | Pelanggan: %s", this.idTransaksi, this.namaPelanggan);
    }

    public String getDetailLengkap() {
        String tgl = (tanggalMasuk != null) ? tanggalMasuk.toString() : "-";
        String status = tersedia ? "Aktif / Siap Proses" : "Selesai / Diambil";
        return getInfoTeks()
                + "\nKategori : " + getKategori()
                + "\nTanggal  : " + tgl
                + "\nStatus   : " + status
                + "\nCatatan  : " + getCatatan();
    }
}