package com.mycompany.projectkepalawangi.model;

public class CuciExpress extends LayananCuci implements BisaGaransi {
    private static final long serialVersionUID = 1L;
    private static final int MENIT_MINIMAL = 5;

    private int estimasiMenit;
    private boolean prioritasVIP;

    public CuciExpress(int idTransaksi, String namaPelanggan, int estimasiMenit, boolean prioritasVIP) {
        super(idTransaksi, namaPelanggan);
        if (estimasiMenit < MENIT_MINIMAL) {
            throw new IllegalArgumentException("Estimasi waktu express minimal " + MENIT_MINIMAL + " menit.");
        }
        this.estimasiMenit = estimasiMenit;
        this.prioritasVIP = prioritasVIP;
    }

    public int getEstimasiMenit() {
        return estimasiMenit;
    }

    public boolean isPrioritasVIP() {
        return prioritasVIP;
    }

    @Override
    public void prosesCuci() {
        System.out.println("Cuci kilat express (" + estimasiMenit + " menit) | VIP: " + (prioritasVIP ? "Ya" : "Tidak"));
    }

    @Override
    public void berikanGaransi() {
        System.out.println("-> [GARANSI EXPRESS] Jaminan selesai sesuai estimasi atau potongan layanan.");
    }

    @Override
    public String getInfoTeks() {
        String vipLabel = prioritasVIP ? "VIP" : "Reguler";
        return String.format("[Express] #%d - %s (%d Menit, %s)", idTransaksi, namaPelanggan, estimasiMenit, vipLabel);
    }
}