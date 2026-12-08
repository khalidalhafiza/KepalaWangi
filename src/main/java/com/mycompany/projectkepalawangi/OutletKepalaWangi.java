package com.mycompany.projectkepalawangi;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class OutletKepalaWangi {
    private String namaOutlet;
    private RuangTunggu ruangTungguUtama;
    private ArrayList<LayananCuci> daftarTransaksi;
    private HashMap<String, Pelanggan> dataPelanggan;

    public OutletKepalaWangi(String namaOutlet) {
        this.namaOutlet = namaOutlet;
        this.ruangTungguUtama = new RuangTunggu("Ruang Tunggu VIP", 25);
        this.daftarTransaksi = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    public void bukaOutlet() {
        System.out.println("\n*** Menginisialisasi sistem " + this.namaOutlet + " ***");
        ruangTungguUtama.bukaRuangan();
    }

    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_kepalawangi.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);
            
            mesinPembeku.writeObject(this.daftarTransaksi);
            mesinPembeku.writeObject(this.dataPelanggan);
            
            mesinPembeku.close();
            System.out.println("-> [SYSTEM LOG] Seluruh data berhasil disimpan (Serialization) ke Harddisk!");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() {
        try {
            File cekFile = new File("data_kepalawangi.dat");
            if (!cekFile.exists()) return;

            FileInputStream fileMasuk = new FileInputStream(cekFile);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);

            this.daftarTransaksi = (ArrayList<LayananCuci>) mesinPembangkit.readObject();
            this.dataPelanggan = (HashMap<String, Pelanggan>) mesinPembangkit.readObject();

            mesinPembangkit.close();
            System.out.println("-> [SYSTEM LOG] Data sistem berhasil dimuat ulang dari penyimpanan.");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
        }
    }

    public void bacaLogTransaksi() {
        System.out.println("\n--- Riwayat Log Transaksi (File I/O Teks) ---");
        try {
            File fileLog = new File("log_transaksi.txt");
            if (!fileLog.exists()) {
                System.out.println("Belum ada log transaksi yang tercatat.");
                return;
            }
            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log.");
        }
    }

    public void tambahTransaksi(LayananCuci layanan) {
        daftarTransaksi.add(layanan);
        System.out.println("Sukses! Transaksi ditambahkan. (Total Transaksi: " + daftarTransaksi.size() + ")");
    }

    public void tambahPelanggan(Pelanggan p) {
        dataPelanggan.put(p.getIdPelanggan(), p);
        System.out.println("Berhasil menambahkan pelanggan!");
    }

    public void lihatSemuaTransaksi() {
        if (daftarTransaksi.isEmpty()) {
            System.out.println("Belum ada data transaksi yang tersimpan.");
            return;
        }
        for (int i = 0; i < daftarTransaksi.size(); i++) {
            System.out.print((i + 1) + ". ");
            daftarTransaksi.get(i).tampilkanInformasi();
            System.out.print(" -> Detail: ");
            daftarTransaksi.get(i).prosesCuci();

            if (daftarTransaksi.get(i) instanceof CetakNota) {
                ((CetakNota) daftarTransaksi.get(i)).cetakNotaTransaksi();
            }
            if (daftarTransaksi.get(i) instanceof BisaGaransi) {
                ((BisaGaransi) daftarTransaksi.get(i)).berikanGaransi();
            }
            System.out.println("----------------------------------------");
        }
        System.out.println("Total Transaksi: " + daftarTransaksi.size());
    }

    public void cariTransaksi(String nama) throws DataTidakDitemukanException {
        System.out.println("Mencari transaksi untuk: " + nama);
        boolean ditemukan = false;
        for (int i = 0; i < daftarTransaksi.size(); i++) {
            if (daftarTransaksi.get(i).getNamaPelanggan().equalsIgnoreCase(nama)) {
                daftarTransaksi.get(i).tampilkanInformasi();
                System.out.print(" -> Detail: ");
                daftarTransaksi.get(i).prosesCuci();

                if (daftarTransaksi.get(i) instanceof CetakNota) {
                    ((CetakNota) daftarTransaksi.get(i)).cetakNotaTransaksi();
                }
                if (daftarTransaksi.get(i) instanceof BisaGaransi) {
                    ((BisaGaransi) daftarTransaksi.get(i)).berikanGaransi();
                }
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new DataTidakDitemukanException("Gagal: Transaksi dengan nama '" + nama + "' tidak ditemukan dalam sistem!");
        }
    }

    public void cariPelanggan(String id) {
        if (dataPelanggan.containsKey(id)) {
            System.out.println("Ditemukan! Nama Pelanggan: " + dataPelanggan.get(id).getNama());
        } else {
            System.out.println("Pelanggan dengan ID tersebut tidak terdaftar.");
        }
    }

    public void lihatSemuaPelanggan() {
        System.out.println("Total Pelanggan Terdaftar: " + dataPelanggan.size());
        for (Pelanggan p : dataPelanggan.values()) {
            System.out.println("- ID: " + p.getIdPelanggan() + " | Nama: " + p.getNama());
        }
    }

    public Pelanggan getPelanggan(String id) {
        return dataPelanggan.get(id);
    }

    public LayananCuci getTransaksiInt(int index) {
        return daftarTransaksi.get(index);
    }

    public int getJumlahTransaksi() {
        return daftarTransaksi.size();
    }
    
    public String getNamaOutlet() {
        return this.namaOutlet;
    }

    public int getJumlahPelanggan() {
        return this.dataPelanggan.size();
    }

    public String getSemuaTransaksiTeks() {
        if (daftarTransaksi.isEmpty()) {
            return "Belum ada data transaksi yang tersimpan di outlet.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarTransaksi.size(); i++) {
            sb.append(i + 1).append(". ")
              .append(daftarTransaksi.get(i).getInfoTeks())
              .append("\n");
        }
        return sb.toString();
    }

    public String cariTransaksiLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaTransaksiTeks();
        }
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        for (LayananCuci item : daftarTransaksi) {
            if (item.getNamaPelanggan().toLowerCase().contains(kataKunci.trim().toLowerCase())) {
                sb.append(nomor++).append(". ")
                  .append(item.getInfoTeks())
                  .append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada transaksi yang cocok dengan nama: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }
    public void setNamaOutlet(String namaOutlet) {
        this.namaOutlet = namaOutlet;
    }

    public boolean isIdPelangganTerdaftar(String id) {
        return dataPelanggan.containsKey(id);
    }

    public ArrayList<LayananCuci> getDaftarTransaksi() {
        return this.daftarTransaksi;
    }

    public ArrayList<Pelanggan> getDaftarPelanggan() {
        return new ArrayList<>(this.dataPelanggan.values());
    }

    public void hapusTransaksi(int index) {
        if (index < 0 || index >= daftarTransaksi.size()) {
            throw new IndexOutOfBoundsException("Indeks transaksi tidak valid.");
        }
        daftarTransaksi.remove(index);
    }

    public LayananCuci cariTransaksiObjek(String nama) throws DataTidakDitemukanException {
        for (LayananCuci item : daftarTransaksi) {
            if (item.getNamaPelanggan().equalsIgnoreCase(nama.trim())) {
                return item;
            }
        }
        throw new DataTidakDitemukanException(
                "Transaksi atas nama '" + nama + "' tidak ditemukan dalam sistem.");
    }

    public String bacaLogTransaksiTeks() {
        File fileLog = new File("log_transaksi.txt");
        if (!fileLog.exists()) {
            return "Belum ada catatan transaksi pada log_transaksi.txt.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(fileLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
        
    }
}