package com.mycompany.projectkepalawangi;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class LayananCuci implements Serializable {
    private static final long serialVersionUID = 1L;
    private int idTransaksi;
    private String namaPelanggan;

    private String kategori = "Reguler";
    private LocalDate tanggalMasuk;
    private String catatan = "-";
    private boolean tersedia = true;

    public LayananCuci(int idTransaksi, String namaPelanggan) {
        this.idTransaksi = idTransaksi;
        this.namaPelanggan = namaPelanggan;
    }

    public abstract void prosesCuci();

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public String getKategori() {
        return (kategori == null) ? "Reguler" : kategori;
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

    public String getCatatan() {
        return (catatan == null || catatan.isBlank()) ? "-" : catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public boolean isTersedia() {
        return tersedia;
    }

    public void setTersedia(boolean tersedia) {
        this.tersedia = tersedia;
    }

    public void tampilkanInformasi() {
        System.out.print("ID: " + idTransaksi + " | Pelanggan: " + namaPelanggan);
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