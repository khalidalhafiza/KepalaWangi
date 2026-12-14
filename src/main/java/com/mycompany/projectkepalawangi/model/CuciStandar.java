package com.mycompany.projectkepalawangi.model;

public class CuciStandar extends LayananCuci implements CetakNota {
    private static final long serialVersionUID = 1L;
    private String jenisHelm;
    private String aromaParfum;

    public CuciStandar(int idTransaksi, String namaPelanggan, String jenisHelm, String aromaParfum) {
        super(idTransaksi, namaPelanggan);
        if (jenisHelm == null || jenisHelm.isBlank()) {
            throw new IllegalArgumentException("Jenis helm tidak boleh kosong.");
        }
        if (aromaParfum == null || aromaParfum.isBlank()) {
            throw new IllegalArgumentException("Aroma parfum tidak boleh kosong.");
        }
        this.jenisHelm = jenisHelm.trim();
        this.aromaParfum = aromaParfum.trim();
    }

    public String getJenisHelm() {
        return jenisHelm;
    }

    public String getAromaParfum() {
        return aromaParfum;
    }

    @Override
    public void prosesCuci() {
        System.out.println("Cuci standar helm (" + jenisHelm + ") dengan parfum aroma " + aromaParfum + ".");
    }

    @Override
    public void cetakNotaTransaksi() {
        System.out.println("-> [NOTA STANDAR] ID #" + idTransaksi + " | " + jenisHelm + " | Parfum: " + aromaParfum);
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Standar] #%d - %s (%s, Parfum: %s)", idTransaksi, namaPelanggan, jenisHelm, aromaParfum);
    }
}