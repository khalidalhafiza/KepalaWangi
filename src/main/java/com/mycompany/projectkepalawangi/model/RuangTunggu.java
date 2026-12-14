package com.mycompany.projectkepalawangi.model;

import java.io.Serializable;

public class RuangTunggu implements Serializable {
    private static final long serialVersionUID = 1L;
    private String namaRuangan;
    private int kapasitasKursi;

    public RuangTunggu(String namaRuangan, int kapasitasKursi) {
        this.namaRuangan = namaRuangan;
        this.kapasitasKursi = kapasitasKursi;
    }

    public void bukaRuangan() {
        System.out.println("-> [" + namaRuangan + "] dibuka. Kapasitas: " + kapasitasKursi + " kursi.");
    }
}