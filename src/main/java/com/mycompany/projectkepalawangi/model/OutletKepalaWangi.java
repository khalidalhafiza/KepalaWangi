package com.mycompany.projectkepalawangi.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

/**
 * Repository / Manager lapisan Model yang mengelola daftar {@link LayananCuci}, data {@link Pelanggan},
 * aturan bisnis, serta serialisasi dan pencatatan log File I/O.
 *
 * @author Tim ProjectKepalaWangi
 * @version 2.0
 */
public class OutletKepalaWangi {
    public static final String DEFAULT_FILE_DATABASE = "data_kepalawangi.dat";
    public static final String DEFAULT_FILE_LOG = TransaksiCuci.DEFAULT_FILE_LOG;
    private static final int PANJANG_MINIMAL_NAMA_OUTLET = 3;

    private String namaOutlet;
    private final String fileDatabase;
    private final String fileLog;
    private final RuangTunggu ruangTungguUtama;
    private final HashMap<String, Pelanggan> dataPelanggan;
    private ArrayList<LayananCuci> daftarTransaksi;

    public OutletKepalaWangi(String namaOutlet) {
        this(namaOutlet, DEFAULT_FILE_DATABASE, DEFAULT_FILE_LOG);
    }

    public OutletKepalaWangi(String namaOutlet, String fileDatabase, String fileLog) {
        setNamaOutlet(namaOutlet);
        this.fileDatabase = fileDatabase;
        this.fileLog = fileLog;
        this.ruangTungguUtama = new RuangTunggu("Ruang Tunggu VIP", 25);
        this.daftarTransaksi = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    public void bukaOutlet() {
        System.out.println("*** Menginisialisasi sistem " + namaOutlet + " ***");
        ruangTungguUtama.bukaRuangan();
    }

    public String getNamaOutlet() {
        return namaOutlet;
    }

    public void setNamaOutlet(String namaOutlet) {
        if (namaOutlet == null || namaOutlet.trim().length() < PANJANG_MINIMAL_NAMA_OUTLET) {
            throw new IllegalArgumentException("Nama outlet minimal " + PANJANG_MINIMAL_NAMA_OUTLET + " karakter.");
        }
        this.namaOutlet = namaOutlet.trim();
    }

    public int getJumlahTransaksi() {
        return this.daftarTransaksi.size();
    }

    public int getJumlahPelanggan() {
        return this.dataPelanggan.size();
    }

    public boolean isIdPelangganTerdaftar(String id) {
        return id != null && dataPelanggan.containsKey(id.trim());
    }

    public Pelanggan getPelanggan(String id) {
        if (id == null) {
            return null;
        }
        return dataPelanggan.get(id.trim());
    }

    public LayananCuci getTransaksiInt(int index) {
        if (index < 0 || index >= daftarTransaksi.size()) {
            throw new IndexOutOfBoundsException("Indeks transaksi tidak valid.");
        }
        return daftarTransaksi.get(index);
    }

    public List<LayananCuci> getDaftarTransaksi() {
        return Collections.unmodifiableList(this.daftarTransaksi);
    }

    public List<Pelanggan> getDaftarPelanggan() {
        return Collections.unmodifiableList(new ArrayList<>(this.dataPelanggan.values()));
    }

    public void tambahTransaksi(LayananCuci transaksiBaru) {
        if (transaksiBaru == null) {
            throw new IllegalArgumentException("Objek transaksi tidak boleh null.");
        }
        for (LayananCuci existing : daftarTransaksi) {
            if (existing.getIdTransaksi() == transaksiBaru.getIdTransaksi()) {
                throw new IllegalArgumentException("ID transaksi " + transaksiBaru.getIdTransaksi() + " sudah terdaftar.");
            }
        }
        daftarTransaksi.add(transaksiBaru);
    }

    public void tambahPelanggan(Pelanggan pelangganBaru) {
        if (pelangganBaru == null) {
            throw new IllegalArgumentException("Objek pelanggan tidak boleh null.");
        }
        if (dataPelanggan.containsKey(pelangganBaru.getIdPelanggan())) {
            throw new IllegalArgumentException(
                    "ID pelanggan " + pelangganBaru.getIdPelanggan() + " sudah terdaftar (duplikasi ditolak)."
            );
        }
        dataPelanggan.put(pelangganBaru.getIdPelanggan(), pelangganBaru);
    }

    public void hapusTransaksi(int index) {
        if (index < 0 || index >= daftarTransaksi.size()) {
            throw new IndexOutOfBoundsException("Indeks transaksi tidak valid.");
        }
        daftarTransaksi.remove(index);
    }

    public void perbaruiKategoriTransaksi(int index, String kategoriBaru) {
        LayananCuci target = getTransaksiInt(index);
        target.setKategori(kategoriBaru);
    }

    public LayananCuci cariTransaksiObjek(String nama) throws DataTidakDitemukanException {
        if (nama == null || nama.isBlank()) {
            throw new DataTidakDitemukanException("Nama pencarian tidak boleh kosong.");
        }
        for (LayananCuci item : daftarTransaksi) {
            if (item.getNamaPelanggan().equalsIgnoreCase(nama.trim())) {
                return item;
            }
        }
        throw new DataTidakDitemukanException(
                "Transaksi atas nama '" + nama.trim() + "' tidak ditemukan dalam sistem."
        );
    }

    /**
     * Memproses transaksi asosiasi pelanggan dan layanan cuci serta menulis ke berkas log.
     *
     * @param idPelanggan ID pelanggan terdaftar
     * @param indexTransaksi indeks layanan cuci pada daftar transaksi
     * @param tanggalProses tanggal pemrosesan transaksi
     * @return teks struk transaksi
     * @throws IOException jika gagal menulis ke berkas log
     * @throws IllegalArgumentException jika input kosong atau ID pelanggan belum terdaftar
     * @throws IllegalStateException jika layanan cuci tidak tersedia
     */
    public String prosesTransaksi(String idPelanggan, int indexTransaksi, LocalDate tanggalProses) throws IOException {
        if (idPelanggan == null || idPelanggan.isBlank() || tanggalProses == null) {
            throw new IllegalArgumentException("ID pelanggan dan tanggal proses wajib diisi.");
        }
        Pelanggan pelanggan = dataPelanggan.get(idPelanggan.trim());
        if (pelanggan == null) {
            throw new IllegalArgumentException(
                    "ID pelanggan \"" + idPelanggan.trim() + "\" belum terdaftar. Daftarkan di tab Manajemen Pelanggan terlebih dahulu."
            );
        }
        LayananCuci item = getTransaksiInt(indexTransaksi);
        if (!item.isTersedia()) {
            throw new IllegalStateException("Layanan \"" + item.getInfoTeks() + "\" berstatus tidak aktif/tersedia.");
        }
        return TransaksiCuci.catatTransaksi(pelanggan, item, tanggalProses, fileLog);
    }

    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileDatabase))) {
            oos.writeObject(this.daftarTransaksi);
            oos.writeObject(this.dataPelanggan);
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() throws IOException, ClassNotFoundException {
        File fileDb = new File(fileDatabase);
        if (!fileDb.exists()) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileDb))) {
            this.daftarTransaksi = (ArrayList<LayananCuci>) ois.readObject();
            HashMap<String, Pelanggan> loadedPelanggan = (HashMap<String, Pelanggan>) ois.readObject();
            this.dataPelanggan.clear();
            this.dataPelanggan.putAll(loadedPelanggan);
        }
    }

    public String bacaLogTransaksiTeks() {
        File berkasLog = new File(fileLog);
        if (!berkasLog.exists()) {
            return "Belum ada catatan transaksi pada " + fileLog + ".";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(berkasLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }
}