package com.mycompany.projectkepalawangi;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private OutletKepalaWangi outletPusat;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    @FXML private Label lblJudulOutlet;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    @FXML private ToggleGroup tgJenisLayanan;
    @FXML private RadioButton rbStandar;
    @FXML private RadioButton rbPremium;
    @FXML private RadioButton rbExpress;

    @FXML private TextField tfIdTransaksi;
    @FXML private Label lblErrorId;
    @FXML private TextField tfNamaPelanggan;
    @FXML private Label lblErrorNama;
    @FXML private ComboBox<String> cbKategori;
    @FXML private Label lblErrorKategori;
    @FXML private DatePicker dpTanggalMasuk;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus1;
    @FXML private TextField tfKhusus1;
    @FXML private Label lblErrorKhusus1;
    @FXML private Label lblKhusus2;
    @FXML private TextField tfKhusus2;
    @FXML private Label lblErrorKhusus2;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkTersedia;

    @FXML private TextField tfCariTransaksi;
    @FXML private ListView<String> lvTransaksi;

    @FXML private TextField tfIdPelanggan;
    @FXML private Label lblErrorIdPelanggan;
    @FXML private TextField tfNamaAnggota;
    @FXML private Label lblErrorNamaAnggota;
    @FXML private TextField tfEmail;
    @FXML private Label lblErrorEmail;
    @FXML private CheckBox chkSetujuAturan;
    @FXML private Label lblErrorSetuju;
    @FXML private ListView<String> lvPelanggan;

    @FXML private TextField tfIdPinjam;
    @FXML private ComboBox<String> cbPilihTransaksi;
    @FXML private DatePicker dpTanggalProses;
    @FXML private TextArea taLogTransaksi;

    @FXML
    public void initialize() {
        cbKategori.getItems().addAll("Reguler", "Member", "VIP", "Komunitas");
        dpTanggalMasuk.setValue(LocalDate.now());
        dpTanggalProses.setValue(LocalDate.now());
    }

    public void initData(OutletKepalaWangi outlet, String namaKasir, Runnable onLogout) {
        this.outletPusat = outlet;
        this.onLogoutCallback = onLogout;
        lblJudulOutlet.setText(outletPusat.getNamaOutlet().toUpperCase());
        lblPetugasAktif.setText("Kasir: " + namaKasir);
        refreshSemuaTampilan();
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbStandar.isSelected()) {
            lblKhusus1.setText("Jenis Helm:");
            tfKhusus1.setPromptText("Full Face / Half Face");
            lblKhusus2.setText("Aroma Parfum:");
            tfKhusus2.setPromptText("Vanilla / Kopi / Lemon");
        } else if (rbPremium.isSelected()) {
            lblKhusus1.setText("Jenis Coating:");
            tfKhusus1.setPromptText("Ceramic / Nano / Wax");
            lblKhusus2.setText("Jumlah Layer:");
            tfKhusus2.setPromptText("Contoh: 2");
        } else {
            lblKhusus1.setText("Estimasi Menit:");
            tfKhusus1.setPromptText("Contoh: 15");
            lblKhusus2.setText("Prioritas VIP:");
            tfKhusus2.setPromptText("true / false");
        }
        lblErrorKhusus1.setText("");
        tfKhusus1.setStyle("");
        lblErrorKhusus2.setText("");
        tfKhusus2.setStyle("");
    }

    @FXML
    private void handleAksiTransaksi(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahTransaksi".equals(sumber.getId())) {
            prosesTambahTransaksi();
        } else if ("btnResetTransaksi".equals(sumber.getId())) {
            resetFormTransaksi();
            lblStatusBar.setText("Form transaksi dibersihkan.");
        }
    }

    @FXML
    private void handleKeyFormTransaksi(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahTransaksi();
        }
    }

    private void prosesTambahTransaksi() {
        bersihkanErrorTransaksi();
        boolean isValid = true;

        String idStr = tfIdTransaksi.getText().trim();
        String nama = tfNamaPelanggan.getText().trim();
        String kategori = cbKategori.getValue();
        LocalDate tglMasuk = dpTanggalMasuk.getValue();
        String k1 = tfKhusus1.getText().trim();
        String k2 = tfKhusus2.getText().trim();

        if (idStr.isEmpty()) {
            setErrorField(tfIdTransaksi, lblErrorId, "ID transaksi wajib diisi.");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaPelanggan, lblErrorNama, "Nama pelanggan wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaPelanggan, lblErrorNama, "Nama minimal 3 karakter.");
            isValid = false;
        }

        if (kategori == null) {
            cbKategori.setStyle("-fx-border-color: #dc2626;");
            lblErrorKategori.setText("Silakan pilih kategori layanan.");
            isValid = false;
        }

        if (tglMasuk == null) {
            dpTanggalMasuk.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal masuk wajib dipilih.");
            isValid = false;
        } else if (tglMasuk.isAfter(LocalDate.now())) {
            dpTanggalMasuk.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal masuk tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (k1.isEmpty()) {
            setErrorField(tfKhusus1, lblErrorKhusus1, "Kolom ini wajib diisi.");
            isValid = false;
        }

        if (k2.isEmpty()) {
            setErrorField(tfKhusus2, lblErrorKhusus2, "Kolom ini wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Validasi Gagal",
                    "Data Transaksi Belum Lengkap atau Tidak Valid",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan."
            );
            return;
        }

        try {
            int idBaru = Integer.parseInt(idStr);
            if (idBaru <= 0) {
                throw new IllegalArgumentException("ID transaksi harus lebih besar dari 0.");
            }

            LayananCuci layananBaru;
            if (rbStandar.isSelected()) {
                layananBaru = new CuciStandar(idBaru, nama, k1, k2);
            } else if (rbPremium.isSelected()) {
                int layer = Integer.parseInt(k2);
                layananBaru = new CuciPremium(idBaru, nama, k1, layer);
            } else {
                int menit = Integer.parseInt(k1);
                boolean vip = Boolean.parseBoolean(k2);
                layananBaru = new CuciExpress(idBaru, nama, menit, vip);
            }

            layananBaru.setKategori(kategori);
            layananBaru.setTanggalMasuk(tglMasuk);
            layananBaru.setCatatan(taCatatan.getText().trim());
            layananBaru.setTersedia(chkTersedia.isSelected());

            outletPusat.tambahTransaksi(layananBaru);
            resetFormTransaksi();
            refreshSemuaTampilan();
            lblStatusBar.setText("Transaksi atas nama \"" + nama + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Berhasil",
                    "Transaksi Tersimpan",
                    "Transaksi baru berhasil ditambahkan ke " + outletPusat.getNamaOutlet() + "."
            );
        } catch (NumberFormatException e) {
            setErrorField(tfIdTransaksi, lblErrorId, "Pastikan ID & nilai angka berupa bilangan bulat.");
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi",
                    "Kolom ID Transaksi / Layer / Estimasi Menit hanya boleh diisi angka bulat."
            );
        } catch (IllegalArgumentException e) {
            setErrorField(tfIdTransaksi, lblErrorId, e.getMessage());
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Aturan Bisnis Dilanggar",
                    "Nilai Tidak Valid",
                    e.getMessage()
            );
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Kesalahan Sistem",
                    "Gagal Menambahkan Transaksi",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListTransaksi(tfCariTransaksi.getText());
        lblStatusBar.setText("Filter aktif: \"" + tfCariTransaksi.getText() + "\"");
    }

    @FXML
    private void handleKlikDaftarTransaksi(MouseEvent event) {
        int idxList = lvTransaksi.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            return;
        }

        LayananCuci terpilih = outletPusat.getTransaksiInt(indeksTampil.get(idxList));
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Detail Transaksi",
                    terpilih.getNamaPelanggan(),
                    terpilih.getDetailLengkap()
            );
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f).",
                    terpilih.getNamaPelanggan(), event.getX(), event.getY()
            ));
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Transaksi (Exact)",
                "Pencarian Nama Pelanggan Tepat",
                "Masukkan nama pelanggan lengkap:",
                ""
        );

        hasil.ifPresent(namaCari -> {
            if (namaCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong", "Nama pencarian tidak boleh kosong.");
                return;
            }
            try {
                LayananCuci ditemukan = outletPusat.cariTransaksiObjek(namaCari);
                DialogHelper.tampilkanAlert(
                        AlertType.INFORMATION,
                        "Transaksi Ditemukan",
                        ditemukan.getNamaPelanggan(),
                        ditemukan.getDetailLengkap()
                );
            } catch (DataTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(
                        AlertType.WARNING,
                        "Tidak Ditemukan",
                        "Exception Tertangkap",
                        e.getMessage()
                );
            }
        });
    }

    @FXML
    private void handlePilihPrioritas(ActionEvent event) {
        try {
            int idxList = lvTransaksi.getSelectionModel().getSelectedIndex();
            if (idxList < 0) {
                throw new NullPointerException("Pilih terlebih dahulu satu transaksi pada daftar.");
            }
            LayananCuci terpilih = outletPusat.getTransaksiInt(indeksTampil.get(idxList));
            List<String> opsiKategori = List.of("Reguler", "Member", "VIP", "Komunitas");
            Optional<String> pilihan = DialogHelper.tampilkanPilihan(
                    "Ubah Kategori Layanan",
                    "Transaksi: " + terpilih.getInfoTeks(),
                    "Pilih kategori baru:",
                    terpilih.getKategori(),
                    opsiKategori
            );

            pilihan.ifPresent(katBaru -> {
                terpilih.setKategori(katBaru);
                muatListTransaksi(tfCariTransaksi.getText());
                lblStatusBar.setText("Kategori diubah menjadi " + katBaru + " untuk " + terpilih.getNamaPelanggan() + ".");
                DialogHelper.tampilkanAlert(
                        AlertType.INFORMATION,
                        "Kategori Diperbarui",
                        "Kategori untuk " + terpilih.getNamaPelanggan() + " kini menjadi: " + katBaru
                );
            });
        } catch (NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    @FXML
    private void handleHapusTransaksi(ActionEvent event) {
        int idxList = lvTransaksi.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih", "Pilih transaksi yang ingin dihapus terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        LayananCuci target = outletPusat.getTransaksiInt(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Transaksi: " + target.getInfoTeks(),
                "Apakah Anda yakin ingin menghapus transaksi ini?"
        );

        if (setuju) {
            outletPusat.hapusTransaksi(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Transaksi \"" + target.getNamaPelanggan() + "\" telah dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data transaksi berhasil dihapus.");
        }
    }

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetPelanggan".equals(sumber.getId())) {
            resetFormPelanggan();
            return;
        }

        bersihkanErrorPelanggan();
        boolean isValid = true;

        String id = tfIdPelanggan.getText().trim();
        String nama = tfNamaAnggota.getText().trim();
        String email = tfEmail.getText().trim();

        if (id.isEmpty()) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID pelanggan wajib diisi.");
            isValid = false;
        } else if (!id.matches("P\\d{3}")) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "Format ID harus 'P' diikuti 3 digit angka (cth: P003).");
            isValid = false;
        } else if (outletPusat.isIdPelangganTerdaftar(id)) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID " + id + " sudah terdaftar.");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaAnggota, lblErrorNamaAnggota, "Nama lengkap wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaAnggota, lblErrorNamaAnggota, "Nama minimal 3 karakter.");
            isValid = false;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            setErrorField(tfEmail, lblErrorEmail, "Format email tidak valid (cth: nama@email.com).");
            isValid = false;
        }

        if (!chkSetujuAturan.isSelected()) {
            lblErrorSetuju.setText("Wajib menyetujui ketentuan cuci helm.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Validasi Pelanggan Gagal",
                    "Periksa kembali kolom ID, Nama, Email, dan persetujuan."
            );
            return;
        }

        outletPusat.tambahPelanggan(new Pelanggan(id, nama, email));
        resetFormPelanggan();
        refreshSemuaTampilan();
        lblStatusBar.setText("Pelanggan baru terdaftar: " + nama + " (" + id + ")");
        DialogHelper.tampilkanAlert(
                AlertType.INFORMATION,
                "Pendaftaran Sukses",
                "Pelanggan " + nama + " berhasil didaftarkan ke sistem."
        );
    }

    @FXML
    private void handleProsesTransaksi(ActionEvent event) {
        String idPel = tfIdPinjam.getText().trim();
        int idxTrx = cbPilihTransaksi.getSelectionModel().getSelectedIndex();
        LocalDate tgl = dpTanggalProses.getValue();

        if (idPel.isEmpty() || idxTrx < 0 || tgl == null) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Form Belum Lengkap",
                    "Lengkapi ID pelanggan, pilihan transaksi, dan tanggal proses."
            );
            return;
        }

        Pelanggan peminjam = outletPusat.getPelanggan(idPel);
        if (peminjam == null) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Pelanggan Tidak Ditemukan",
                    "ID '" + idPel + "' belum terdaftar. Daftarkan di tab Manajemen Pelanggan terlebih dahulu."
            );
            return;
        }

        LayananCuci item = outletPusat.getTransaksiInt(idxTrx);
        String struk = TransaksiCuci.prosesTransaksiGUI(peminjam, item, tgl);
        taLogTransaksi.setText(outletPusat.bacaLogTransaksiTeks());
        lblStatusBar.setText("Transaksi asosiasi dicatat untuk " + peminjam.getNama() + ".");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Transaksi", "Transaksi Berhasil", struk);
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogTransaksi.setText(outletPusat.bacaLogTransaksiTeks());
        lblStatusBar.setText("File log_transaksi.txt berhasil dimuat ulang.");
    }

    @FXML
    private void handleUbahNamaOutlet(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Outlet",
                "Pembaruan Identitas Outlet",
                "Masukkan nama outlet baru:",
                outletPusat.getNamaOutlet()
        );

        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Terlalu Pendek", "Nama outlet minimal 3 karakter.");
                return;
            }
            outletPusat.setNamaOutlet(namaBaru.trim());
            lblJudulOutlet.setText(outletPusat.getNamaOutlet().toUpperCase());
            lblStatusBar.setText("Nama outlet diubah menjadi: " + namaBaru.trim());
        });
    }

    @FXML
    public void handleSimpanData() {
        outletPusat.simpanDataKeFile();
        lblStatusBar.setText("Data transaksi & pelanggan disimpan ke data_kepalawangi.dat.");
        DialogHelper.tampilkanAlert(
                AlertType.INFORMATION,
                "Penyimpanan Berhasil",
                "Seluruh data telah diserialisasi ke data_kepalawangi.dat."
        );
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout",
                "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?"
        );

        if (setuju && onLogoutCallback != null) {
            outletPusat.simpanDataKeFile();
            onLogoutCallback.run();
        }
    }

    public void refreshSemuaTampilan() {
        muatListTransaksi(tfCariTransaksi.getText());

        lvPelanggan.getItems().clear();
        for (Pelanggan p : outletPusat.getDaftarPelanggan()) {
            lvPelanggan.getItems().add(p.getIdPelanggan() + " - " + p.getNama() + " (" + p.getEmail() + ")");
        }

        cbPilihTransaksi.getItems().clear();
        for (LayananCuci item : outletPusat.getDaftarTransaksi()) {
            cbPilihTransaksi.getItems().add(item.getInfoTeks() + " [" + item.getKategori() + "]");
        }

        taLogTransaksi.setText(outletPusat.bacaLogTransaksiTeks());
        lblStatistik.setText(
                "Transaksi: " + outletPusat.getJumlahTransaksi()
                + " | Pelanggan: " + outletPusat.getJumlahPelanggan()
        );
    }

    private void muatListTransaksi(String filter) {
        lvTransaksi.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        ArrayList<LayananCuci> semua = outletPusat.getDaftarTransaksi();

        for (int i = 0; i < semua.size(); i++) {
            LayananCuci item = semua.get(i);
            if (kunci.isEmpty() || item.getNamaPelanggan().toLowerCase().contains(kunci)) {
                lvTransaksi.getItems().add(
                        (indeksTampil.size() + 1) + ". " + item.getInfoTeks() + " [" + item.getKategori() + "]"
                );
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle("-fx-border-color: #dc2626;");
        labelError.setText(pesan);
    }

    private void bersihkanErrorTransaksi() {
        tfIdTransaksi.setStyle("");
        lblErrorId.setText("");
        tfNamaPelanggan.setStyle("");
        lblErrorNama.setText("");
        cbKategori.setStyle("");
        lblErrorKategori.setText("");
        dpTanggalMasuk.setStyle("");
        lblErrorTanggal.setText("");
        tfKhusus1.setStyle("");
        lblErrorKhusus1.setText("");
        tfKhusus2.setStyle("");
        lblErrorKhusus2.setText("");
    }

    private void bersihkanErrorPelanggan() {
        tfIdPelanggan.setStyle("");
        lblErrorIdPelanggan.setText("");
        tfNamaAnggota.setStyle("");
        lblErrorNamaAnggota.setText("");
        tfEmail.setStyle("");
        lblErrorEmail.setText("");
        lblErrorSetuju.setText("");
    }

    private void resetFormTransaksi() {
        bersihkanErrorTransaksi();
        tfIdTransaksi.clear();
        tfNamaPelanggan.clear();
        cbKategori.setValue(null);
        dpTanggalMasuk.setValue(LocalDate.now());
        tfKhusus1.clear();
        tfKhusus2.clear();
        taCatatan.clear();
        chkTersedia.setSelected(true);
    }

    private void resetFormPelanggan() {
        bersihkanErrorPelanggan();
        tfIdPelanggan.clear();
        tfNamaAnggota.clear();
        tfEmail.clear();
        chkSetujuAturan.setSelected(false);
    }
}