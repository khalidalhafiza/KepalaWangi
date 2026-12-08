package com.mycompany.projectkepalawangi;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class TransaksiCuci {
    public static void prosesCuciTransaksi(Pelanggan pelanggan, LayananCuci layanan) {
        System.out.println("\n--- STRUK TRANSAKSI CUCI ---");
        System.out.println("Pelanggan : " + pelanggan.getNama() + " (ID: " + pelanggan.getIdPelanggan() + ")");
        System.out.print("Layanan   : ");
        layanan.tampilkanInformasi();
        System.out.print(" -> Proses: ");
        layanan.prosesCuci();

        if (layanan instanceof CetakNota) {
            ((CetakNota) layanan).cetakNotaTransaksi();
        }
        if (layanan instanceof BisaGaransi) {
            ((BisaGaransi) layanan).berikanGaransi();
        }
        System.out.println("Status    : Transaksi berhasil dicatat di sistem.");
        System.out.println("-------------------------------------------");

        try (FileWriter pipaTulis = new FileWriter("log_transaksi.txt", true)) {
            String log = "Pelanggan: " + pelanggan.getNama() + " | ID: " + pelanggan.getIdPelanggan() + "\n";
            pipaTulis.write(log);
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log transaksi ke file. " + e.getMessage());
        }
    }

    public static String prosesTransaksiGUI(Pelanggan pelanggan, LayananCuci layanan, LocalDate tanggalProses) {
        StringBuilder struk = new StringBuilder();
        struk.append("Pelanggan : ").append(pelanggan.getNama()).append(" (").append(pelanggan.getIdPelanggan()).append(")\n");
        struk.append("Transaksi : ").append(layanan.getInfoTeks()).append("\n");
        struk.append("Tanggal   : ").append(tanggalProses).append("\n");
        struk.append("Status    : Berhasil dicatat di sistem.\n");

        if (layanan instanceof BisaGaransi) {
            struk.append("Garansi   : Termasuk garansi cuci ulang sesuai ketentuan.");
        } else {
            struk.append("Garansi   : Layanan standar tanpa garansi tambahan.");
        }

        try (FileWriter pipaTulis = new FileWriter("log_transaksi.txt", true)) {
            String log = "[" + tanggalProses + "] Pelanggan: " + pelanggan.getNama()
                    + " (" + pelanggan.getIdPelanggan() + ") | Layanan: " + layanan.getInfoTeks() + "\n";
            pipaTulis.write(log);
        } catch (IOException e) {
            struk.append("\n[Peringatan Log] Gagal menulis log_transaksi.txt: ").append(e.getMessage());
        }
        return struk.toString();
    }
}