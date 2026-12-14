package com.mycompany.projectkepalawangi.test;

import com.mycompany.projectkepalawangi.model.CuciExpress;
import com.mycompany.projectkepalawangi.model.CuciPremium;
import com.mycompany.projectkepalawangi.model.CuciStandar;
import com.mycompany.projectkepalawangi.model.LayananCuci;
import com.mycompany.projectkepalawangi.model.OutletKepalaWangi;
import com.mycompany.projectkepalawangi.model.Pelanggan;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

public class ModelTest {
    public static void main(String[] args) {
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST PROJECTKEPALAWANGI ===");

        // TC-01 (Positive): Pembuatan objek CuciStandar valid
        try {
            CuciStandar trx = new CuciStandar(101, "Iman", "Full Face", "Vanilla");
            assert "Iman".equals(trx.getNamaPelanggan()) : "Nama pelanggan tidak sesuai";
            System.out.println("[PASS] TC-01: Pembuatan objek CuciStandar valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-01: " + e.getMessage());
        }

        // TC-02 (Negative): Menolak ID transaksi tidak valid
        try {
            new CuciExpress(0, "Mesi", 15, true);
            System.out.println("[FAIL] TC-02: Seharusnya melempar IllegalArgumentException.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-02: ID transaksi tidak valid ditolak -> " + e.getMessage());
        }

        // TC-03 (Negative): Menolak format ID pelanggan salah
        try {
            new Pelanggan("ABC", "Garaa Ga", "garaa@mail.com");
            System.out.println("[FAIL] TC-03: Seharusnya menolak format ID pelanggan.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-03: Validasi format ID pelanggan tepat -> " + e.getMessage());
        }

        // TC-04 (Negative & Encapsulation): unmodifiableList & akurasi jumlah
        try {
            OutletKepalaWangi model = new OutletKepalaWangi("Uji Enkapsulasi", "test_kw.dat", "test_kw.txt");
            model.tambahTransaksi(new CuciPremium(102, "Garaa", "Ceramic", 2));
            assert model.getJumlahTransaksi() == 1 : "Jumlah transaksi seharusnya 1";
            List<LayananCuci> readOnly = model.getDaftarTransaksi();
            readOnly.clear();
            System.out.println("[FAIL] TC-04: Seharusnya melempar UnsupportedOperationException.");
        } catch (UnsupportedOperationException e) {
            System.out.println("[PASS] TC-04: Enkapsulasi unmodifiableList & getJumlahTransaksi valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-04: " + e.getMessage());
        }

        // TC-05 (Negative): Penolakan duplikasi ID pelanggan
        try {
            OutletKepalaWangi model = new OutletKepalaWangi("Uji Duplikasi", "test_kw.dat", "test_kw.txt");
            model.tambahPelanggan(new Pelanggan("P001", "El Iman", "iman@mail.com"));
            model.tambahPelanggan(new Pelanggan("P001", "Iman Duplikat", "iman2@mail.com"));
            System.out.println("[FAIL] TC-05: Seharusnya menolak duplikasi ID pelanggan.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-05: Duplikasi ID pelanggan ditolak di Model.");
        }

        // TC-06 (Integration): Persistensi File I/O (.dat dan .txt)
        String fileDbUji = "test_kepalawangi.dat";
        String fileLogUji = "test_log_kepalawangi.txt";
        try {
            OutletKepalaWangi modelSimpan = new OutletKepalaWangi("Uji I/O", fileDbUji, fileLogUji);
            modelSimpan.tambahTransaksi(new CuciStandar(104, "Iman", "Half Face", "Kopi"));
            modelSimpan.tambahPelanggan(new Pelanggan("P003", "El Iman", "iman@mail.com"));
            modelSimpan.prosesTransaksi("P003", 0, LocalDate.now());
            modelSimpan.simpanDataKeFile();

            OutletKepalaWangi modelMuat = new OutletKepalaWangi("Uji I/O", fileDbUji, fileLogUji);
            modelMuat.muatDataDariFile();

            LayananCuci ditemukan = modelMuat.cariTransaksiObjek("Iman");
            assert ditemukan != null && modelMuat.getJumlahTransaksi() == 1 : "Transaksi gagal dimuat";
            assert modelMuat.getJumlahPelanggan() == 1 : "Pelanggan gagal dimuat";
            assert modelMuat.bacaLogTransaksiTeks().contains("P003") : "Log transaksi tidak tercatat";
            System.out.println("[PASS] TC-06: Integrasi File I/O (.dat & .txt) berhasil.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-06: " + e.getMessage());
        } finally {
            new File(fileDbUji).delete();
            new File(fileLogUji).delete();
        }
    }
}