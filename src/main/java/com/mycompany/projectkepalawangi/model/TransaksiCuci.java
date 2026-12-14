package com.mycompany.projectkepalawangi.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Layanan transaksi asosiasi antara {@link Pelanggan} dan {@link LayananCuci} beserta pencatatan log teks.
 *
 * @author Tim ProjectKepalaWangi
 * @version 2.0
 */
public class TransaksiCuci {
    public static final String DEFAULT_FILE_LOG = "log_transaksi.txt";

    public static String catatTransaksi(Pelanggan pelanggan, LayananCuci layanan, LocalDate tanggalProses, String pathLog)
            throws IOException {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Data pelanggan tidak boleh null.");
        }
        if (layanan == null) {
            throw new IllegalArgumentException("Data layanan cuci tidak boleh null.");
        }
        if (tanggalProses == null) {
            throw new IllegalArgumentException("Tanggal transaksi tidak boleh kosong.");
        }

        StringBuilder struk = new StringBuilder();
        struk.append("Pelanggan : ").append(pelanggan.getNama()).append(" (").append(pelanggan.getIdPelanggan()).append(")\n");
        struk.append("Layanan   : ").append(layanan.getInfoTeks()).append("\n");
        struk.append("Tanggal   : ").append(tanggalProses).append("\n");
        struk.append("Status    : Berhasil dicatat di sistem.\n");

        if (layanan instanceof BisaGaransi) {
            ((BisaGaransi) layanan).berikanGaransi();
            struk.append("Garansi   : Termasuk garansi cuci ulang sesuai ketentuan.");
        } else {
            struk.append("Garansi   : Layanan standar tanpa garansi tambahan.");
        }

        try (FileWriter pipaTulis = new FileWriter(pathLog, true)) {
            String log = "[" + tanggalProses + "] Pelanggan: " + pelanggan.getNama()
                    + " (" + pelanggan.getIdPelanggan() + ") | Layanan: " + layanan.getInfoTeks() + "\n";
            pipaTulis.write(log);
        }

        return struk.toString();
    }
}