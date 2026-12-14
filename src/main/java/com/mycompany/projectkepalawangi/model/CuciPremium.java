package com.mycompany.projectkepalawangi.model;

public class CuciPremium extends LayananCuci implements CetakNota, BisaGaransi {
    private static final long serialVersionUID = 1L;
    private static final int LAYER_MINIMAL = 1;

    private String jenisCoating;
    private int jumlahLayer;

    public CuciPremium(int idTransaksi, String namaPelanggan, String jenisCoating, int jumlahLayer) {
        super(idTransaksi, namaPelanggan);
        if (jenisCoating == null || jenisCoating.isBlank()) {
            throw new IllegalArgumentException("Jenis coating tidak boleh kosong.");
        }
        if (jumlahLayer < LAYER_MINIMAL) {
            throw new IllegalArgumentException("Jumlah layer harus minimal " + LAYER_MINIMAL + ".");
        }
        this.jenisCoating = jenisCoating.trim();
        this.jumlahLayer = jumlahLayer;
    }

    public String getJenisCoating() {
        return jenisCoating;
    }

    public int getJumlahLayer() {
        return jumlahLayer;
    }

    @Override
    public void prosesCuci() {
        System.out.println("Cuci detailing premium + coating " + jenisCoating + " (" + jumlahLayer + " layer).");
    }

    @Override
    public void cetakNotaTransaksi() {
        System.out.println("-> [NOTA PREMIUM] ID #" + idTransaksi + " | Coating: " + jenisCoating + " (" + jumlahLayer + "x)");
    }

    @Override
    public void berikanGaransi() {
        System.out.println("-> [GARANSI] Termasuk garansi cuci ulang jika berembun/kusam.");
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Premium] #%d - %s (Coating: %s, %d Layer)", idTransaksi, namaPelanggan, jenisCoating, jumlahLayer);
    }
}