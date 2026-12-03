
package com.SistemTol.controller;

import com.SistemTol.dao.BusDAO;
import com.SistemTol.dao.DatabaseConnection;
import com.SistemTol.dao.GerbangTolDAO;
import com.SistemTol.dao.KendaraanDAO;
import com.SistemTol.dao.KartuElektronikDAO;
import com.SistemTol.dao.MobilDAO;
import com.SistemTol.dao.TrukDAO;
import com.SistemTol.dao.TransaksiDAO;
import com.SistemTol.model.*;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainController {

    @FXML private ComboBox<String> comboKendaraan;
    @FXML private VBox boxDetail;
    @FXML private Label lblDetail;
    @FXML private ComboBox<String> comboDetail;
    @FXML private TextField txtNomorPolisi;
    @FXML private ComboBox<String> comboGerbangAwal;
    @FXML private ComboBox<String> comboGerbangTujuan;
    @FXML private TextField txtNomorKartu;
    @FXML private TextField txtSaldo;

    private final KendaraanDAO kendaraanDAO = new KendaraanDAO();
    private final KartuElektronikDAO kartuDAO = new KartuElektronikDAO();
    private final MobilDAO mobilDAO = new MobilDAO();
    private final TrukDAO trukDAO = new TrukDAO();
    private final BusDAO busDAO = new BusDAO();
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final GerbangTolDAO gerbangDAO = new GerbangTolDAO();

    // Teks pilihan di ComboBox (mis. "i001 - Jakarta") -> objek GerbangTol
    private final Map<String, GerbangTol> daftarGerbang =
        new LinkedHashMap<>();

    @FXML
    public void initialize() {

        comboKendaraan.getItems().addAll(
            "Mobil", "Bus", "Truk"
        );

        muatGerbang();
    }

    // Pilihan tambahan muncul sesuai jenis kendaraan yang dipilih
    @FXML
    private void handleJenisDipilih() {

        String jenis = comboKendaraan.getValue();

        comboDetail.getSelectionModel().clearSelection();
        comboDetail.getItems().clear();

        if (jenis == null) {
            tampilkanDetail(false);
            return;
        }

        switch (jenis) {

            case "Mobil":
                lblDetail.setText("Tipe Mobil");
                comboDetail.setPromptText("Pilih tipe mobil");
                comboDetail.getItems().addAll("Reguler", "Electric", "Hybrid");
                break;

            case "Truk":
                lblDetail.setText("Jumlah Roda Truk");
                comboDetail.setPromptText("Pilih jumlah roda");
                comboDetail.getItems().addAll("4", "6", "10");
                break;

            case "Bus":
                lblDetail.setText("Rute Bus");
                comboDetail.setPromptText("Pilih rute bus");
                comboDetail.getItems().addAll("AKAP", "AKDP", "Pariwisata");
                break;

            default:
                tampilkanDetail(false);
                return;
        }

        tampilkanDetail(true);
    }

    private void tampilkanDetail(boolean tampil) {

        if (boxDetail.isVisible() == tampil) {
            return;
        }

        boxDetail.setVisible(tampil);
        boxDetail.setManaged(tampil);

        // Sesuaikan tinggi jendela dengan isi form
        if (comboKendaraan.getScene() != null) {
            comboKendaraan.getScene().getWindow().sizeToScene();
        }
    }

    // Daftar gerbang diambil dari tabel gerbang_tol (satu sumber data)
    private void muatGerbang() {

        List<GerbangTol> daftar = gerbangDAO.getAll();

        daftarGerbang.clear();

        for (GerbangTol gerbang : daftar) {
            daftarGerbang.put(gerbang.toString(), gerbang);
        }

        comboGerbangAwal.getItems().setAll(daftarGerbang.keySet());
        comboGerbangTujuan.getItems().setAll(daftarGerbang.keySet());

        if (daftar.isEmpty()) {

            // Alert tidak boleh ditampilkan langsung saat FXML dimuat
            Platform.runLater(() -> tampilkanPesan(
                Alert.AlertType.ERROR,
                "Gagal",
                "Data gerbang tol tidak dapat dimuat dari database.\n"
                + "Periksa config.properties dan pastikan PostgreSQL berjalan."
            ));
        }
    }

    // ==========================================
    // PROSES TRANSAKSI
    // ==========================================

    @FXML
    private void handleProses() {

        // ---------- 1. VALIDASI INPUT ----------
        // Tahap ini belum menulis apa pun ke database.

        if (comboKendaraan.getValue() == null ||
            comboDetail.getValue() == null ||
            comboGerbangAwal.getValue() == null ||
            comboGerbangTujuan.getValue() == null ||
            txtNomorPolisi.getText().trim().isEmpty() ||
            txtNomorKartu.getText().trim().isEmpty() ||
            txtSaldo.getText().trim().isEmpty()) {

            tampilkanPesan(
                Alert.AlertType.WARNING,
                "Peringatan",
                "Semua data harus diisi."
            );

            return;
        }

        String jenis = comboKendaraan.getValue();
        String nomorPolisi = txtNomorPolisi.getText().trim();
        String nomorKartu = txtNomorKartu.getText().trim();

        if (comboGerbangAwal.getValue().equals(
                comboGerbangTujuan.getValue())) {

            tampilkanPesan(
                Alert.AlertType.WARNING,
                "Peringatan",
                "Gerbang awal dan gerbang tujuan tidak boleh sama."
            );

            return;
        }

        double saldoInput;

        try {
            saldoInput = Double.parseDouble(txtSaldo.getText().trim());

        } catch (NumberFormatException e) {

            tampilkanPesan(
                Alert.AlertType.WARNING,
                "Peringatan",
                "Saldo harus berupa angka."
            );

            return;
        }

        if (!Double.isFinite(saldoInput) || saldoInput < 0) {

            tampilkanPesan(
                Alert.AlertType.WARNING,
                "Peringatan",
                "Saldo harus berupa angka positif atau nol."
            );

            return;
        }

        GerbangTol gerbangAwal =
            daftarGerbang.get(comboGerbangAwal.getValue());

        GerbangTol gerbangTujuan =
            daftarGerbang.get(comboGerbangTujuan.getValue());

        if (gerbangAwal == null || gerbangTujuan == null ||
            !gerbangAwal.isValid() || !gerbangTujuan.isValid()) {

            tampilkanPesan(
                Alert.AlertType.WARNING,
                "Peringatan",
                "Gerbang tol tidak valid."
            );

            return;
        }

        Kendaraan kendaraan = buatKendaraan(
            jenis, nomorPolisi, comboDetail.getValue()
        );

        if (kendaraan == null) {

            tampilkanPesan(
                Alert.AlertType.WARNING,
                "Peringatan",
                "Jenis kendaraan tidak valid."
            );

            return;
        }

        // ---------- 2. SEMUA OPERASI DATABASE DALAM SATU TRANSAKSI ----------
        // Kendaraan baru, kartu baru, saldo, dan riwayat transaksi
        // disimpan bersama-sama (commit) atau dibatalkan bersama (rollback).

        Connection conn = DatabaseConnection.getConnection();

        if (conn == null) {

            tampilkanPesan(
                Alert.AlertType.ERROR,
                "Gagal",
                "Koneksi database gagal.\n"
                + "Periksa config.properties dan pastikan PostgreSQL berjalan."
            );

            return;
        }

        Transaksi transaksi = null;

        try {

            conn.setAutoCommit(false);

            transaksi = jalankanTransaksi(
                conn,
                kendaraan,
                jenis,
                gerbangAwal,
                gerbangTujuan,
                nomorKartu,
                saldoInput
            );

            conn.commit();

        } catch (DataTidakValidException e) {

            batalkan(conn);

            tampilkanPesan(
                Alert.AlertType.WARNING,
                "Peringatan",
                e.getMessage()
            );

            return;

        } catch (SQLException | RuntimeException e) {

            batalkan(conn);

            tampilkanPesan(
                Alert.AlertType.ERROR,
                "Gagal",
                "Transaksi dibatalkan, tidak ada data yang tersimpan.\n"
                + e.getMessage()
            );

            e.printStackTrace();

            return;

        } finally {

            tutup(conn);
        }

        // ---------- 3. STRUK (setelah data pasti tersimpan) ----------

        transaksi.cetak();

        tampilkanStruk(
            transaksi,
            kendaraan,
            gerbangAwal,
            gerbangTujuan,
            nomorKartu
        );
    }

    // Seluruh langkah database. Dipanggil di dalam transaksi:
    // exception apa pun membuat pemanggil melakukan rollback.
    private Transaksi jalankanTransaksi(
        Connection conn,
        Kendaraan kendaraan,
        String jenis,
        GerbangTol gerbangAwal,
        GerbangTol gerbangTujuan,
        String nomorKartu,
        double saldoInput
    ) throws SQLException, DataTidakValidException {

        String nomorPolisi = kendaraan.getNomorPolisi();

        // KENDARAAN
        if (kendaraanDAO.sudahAda(conn, nomorPolisi)) {

            String jenisTerdaftar =
                kendaraanDAO.getJenis(conn, nomorPolisi);

            if (jenisTerdaftar == null) {
                throw new SQLException(
                    "Data kendaraan gagal diperiksa."
                );
            }

            if (!jenisTerdaftar.equalsIgnoreCase(jenis)) {
                throw new DataTidakValidException(
                    "Nomor polisi tersebut sudah terdaftar sebagai "
                    + jenisTerdaftar
                    + ". Gunakan jenis kendaraan yang sesuai."
                );
            }

        } else if (!kendaraanDAO.simpan(conn, kendaraan)) {

            throw new SQLException("Kendaraan gagal disimpan.");
        }

        // DETAIL KENDARAAN (tabel mobil / truk / bus)
        simpanDetailKendaraan(conn, kendaraan);

        // KARTU ELEKTRONIK
        boolean kartuBaru = !kartuDAO.sudahAda(conn, nomorKartu);

        if (kartuBaru && !kartuDAO.simpan(
                conn, new KartuElektronik(nomorKartu, saldoInput))) {

            throw new SQLException("Kartu gagal disimpan.");
        }

        double saldoAktual = kartuDAO.getSaldo(conn, nomorKartu);

        if (saldoAktual < 0) {
            throw new SQLException("Saldo kartu tidak ditemukan.");
        }

        // Kartu sudah terdaftar: tampilkan saldo dari database
        if (!kartuBaru) {
            txtSaldo.setText(String.valueOf(saldoAktual));
        }

        // PROSES PEMBAYARAN
        KartuElektronik kartu =
            new KartuElektronik(nomorKartu, saldoAktual);

        Transaksi transaksi = new Transaksi(
            kendaraan,
            gerbangAwal,
            gerbangTujuan,
            kartu
        );

        transaksi.proses();

        if (transaksi.isBerhasil() && !kartuDAO.updateSaldo(
                conn, nomorKartu, transaksi.getSaldoAkhir())) {

            throw new SQLException("Saldo gagal diperbarui.");
        }

        // RIWAYAT TRANSAKSI
        if (!transaksiDAO.simpan(conn, transaksi)) {
            throw new SQLException("Transaksi gagal disimpan.");
        }

        return transaksi;
    }

    // Menyimpan tipe / roda / rute. Jika sudah tercatat, nilainya harus sama.
    private void simpanDetailKendaraan(Connection conn, Kendaraan kendaraan)
            throws SQLException, DataTidakValidException {

        String nomorPolisi = kendaraan.getNomorPolisi();

        if (kendaraan instanceof Mobil mobil) {

            String lama = mobilDAO.getTipe(conn, nomorPolisi);

            if (lama == null) {
                if (!mobilDAO.simpan(conn, mobil)) {
                    throw new SQLException("Data mobil gagal disimpan.");
                }
            } else if (!lama.equalsIgnoreCase(mobil.getTipe())) {
                throw new DataTidakValidException(
                    "Nomor polisi tersebut sudah terdaftar dengan tipe "
                    + lama + "."
                );
            }

        } else if (kendaraan instanceof Truk truk) {

            Integer lama = trukDAO.getRoda(conn, nomorPolisi);

            if (lama == null) {
                if (!trukDAO.simpan(conn, truk)) {
                    throw new SQLException("Data truk gagal disimpan.");
                }
            } else if (lama != truk.getRoda()) {
                throw new DataTidakValidException(
                    "Nomor polisi tersebut sudah terdaftar dengan "
                    + lama + " roda."
                );
            }

        } else if (kendaraan instanceof Bus bus) {

            String lama = busDAO.getRute(conn, nomorPolisi);

            if (lama == null) {
                if (!busDAO.simpan(conn, bus)) {
                    throw new SQLException("Data bus gagal disimpan.");
                }
            } else if (!lama.equalsIgnoreCase(bus.getRute())) {
                throw new DataTidakValidException(
                    "Nomor polisi tersebut sudah terdaftar dengan rute "
                    + lama + "."
                );
            }
        }
    }

    private Kendaraan buatKendaraan(
        String jenis, String nomorPolisi, String detail
    ) {

        switch (jenis) {

            case "Mobil":
                return new Mobil(nomorPolisi, detail);

            case "Bus":
                return new Bus(nomorPolisi, detail);

            case "Truk":
                try {
                    return new Truk(nomorPolisi, Integer.parseInt(detail));
                } catch (NumberFormatException e) {
                    return null;
                }

            default:
                return null;
        }
    }

    private void batalkan(Connection conn) {

        try {
            conn.rollback();

        } catch (SQLException e) {
            System.out.println("Rollback gagal: " + e.getMessage());
        }
    }

    private void tutup(Connection conn) {

        try {
            conn.close();

        } catch (SQLException e) {
            System.out.println("Gagal menutup koneksi: " + e.getMessage());
        }
    }

    // Kesalahan data dari pengguna (bukan kesalahan database)
    private static class DataTidakValidException extends Exception {

        DataTidakValidException(String pesan) {
            super(pesan);
        }
    }

    // ==========================================
    // TAMPILAN STRUK TRANSAKSI
    // ==========================================

    private void tampilkanStruk(
        Transaksi transaksi,
        Kendaraan kendaraan,
        GerbangTol gerbangAwal,
        GerbangTol gerbangTujuan,
        String nomorKartu
    ) {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Struk Transaksi E-Toll");
        dialog.setHeaderText(null);

        dialog.getDialogPane()
              .getButtonTypes()
              .add(ButtonType.CLOSE);

        dialog.getDialogPane().setPrefWidth(480);

        VBox struk = new VBox(12);

        struk.setPadding(new Insets(25));
        struk.setAlignment(Pos.CENTER);

        struk.setStyle(
            "-fx-background-color: white;"
            + "-fx-border-color: #DCE4EF;"
            + "-fx-border-radius: 8;"
            + "-fx-background-radius: 8;"
        );

        // HEADER
        Label namaSistem = new Label("SISTEM TOL JAGORAWI");

        namaSistem.setStyle(
            "-fx-font-size: 20px;"
            + "-fx-font-weight: bold;"
            + "-fx-text-fill: #245FA8;"
        );

        Label judul = new Label("BUKTI PEMBAYARAN E-TOLL");

        judul.setStyle(
            "-fx-font-size: 13px;"
            + "-fx-font-weight: bold;"
            + "-fx-text-fill: #52647A;"
        );

        Label garisAtas = new Label(
            "------------------------------------------"
        );

        garisAtas.setStyle(
            "-fx-text-fill: #AAB8C9;"
        );

        // STATUS TRANSAKSI
        Label status = new Label(
            transaksi.isBerhasil()
                ? "TRANSAKSI BERHASIL"
                : "TRANSAKSI GAGAL"
        );

        status.setMaxWidth(Double.MAX_VALUE);
        status.setAlignment(Pos.CENTER);
        status.setPadding(new Insets(10));

        if (transaksi.isBerhasil()) {

            status.setStyle(
                "-fx-background-color: #E5F6EC;"
                + "-fx-text-fill: #198754;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 6;"
                + "-fx-font-size: 14px;"
            );

        } else {

            status.setStyle(
                "-fx-background-color: #FCE8E8;"
                + "-fx-text-fill: #DC3545;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 6;"
                + "-fx-font-size: 14px;"
            );
        }

        // INFORMASI TRANSAKSI
        VBox informasi = new VBox(9);

        informasi.getChildren().addAll(
            buatBaris(
                "Nomor Transaksi",
                transaksi.getIdTransaksi()
            ),

            buatBaris(
                "Tanggal",
                transaksi.getTanggal()
            ),

            buatBaris(
                "Nomor Polisi",
                kendaraan.getNomorPolisi()
            ),

            buatBaris(
                "Jenis Kendaraan",
                kendaraan.getJenis()
            ),

            buatBaris(
                "Golongan",
                kendaraan.getGolongan()
            ),

            buatBaris(
                "Nomor Kartu",
                nomorKartu
            ),

            buatBaris(
                "Gerbang Awal",
                gerbangAwal.getNama()
            ),

            buatBaris(
                "Gerbang Tujuan",
                gerbangTujuan.getNama()
            )
        );

        Label garisTarif = new Label(
            "------------------------------------------"
        );

        garisTarif.setStyle(
            "-fx-text-fill: #AAB8C9;"
        );

        // INFORMASI PEMBAYARAN
        VBox pembayaran = new VBox(10);

        pembayaran.getChildren().addAll(
            buatBaris(
                "Tarif Tol",
                formatRupiah(transaksi.getTarif())
            ),

            buatBaris(
                "Saldo Awal",
                formatRupiah(transaksi.getSaldoAwal())
            ),

            buatBaris(
                "Saldo Akhir",
                formatRupiah(transaksi.getSaldoAkhir())
            )
        );

        if (!transaksi.isBerhasil()) {

            Label keterangan = new Label(
                "Pembayaran tidak dapat dilakukan karena "
                + "saldo kartu tidak mencukupi."
            );

            keterangan.setWrapText(true);

            keterangan.setStyle(
                "-fx-text-fill: #DC3545;"
                + "-fx-font-size: 11px;"
            );

            pembayaran.getChildren().add(keterangan);
        }

        Label garisBawah = new Label(
            "------------------------------------------"
        );

        garisBawah.setStyle(
            "-fx-text-fill: #AAB8C9;"
        );

        // FOOTER
        Label footer = new Label(
            "Terima kasih telah menggunakan layanan kami."
        );

        footer.setWrapText(true);
        footer.setAlignment(Pos.CENTER);

        footer.setStyle(
            "-fx-font-size: 11px;"
            + "-fx-text-fill: #718096;"
        );

        // MENYUSUN STRUK
        struk.getChildren().addAll(
            namaSistem,
            judul,
            garisAtas,
            status,
            informasi,
            garisTarif,
            pembayaran,
            garisBawah,
            footer
        );

        dialog.getDialogPane().setContent(struk);

        dialog.showAndWait();
    }

    // ==========================================
    // MEMBUAT BARIS INFORMASI STRUK
    // ==========================================

    private HBox buatBaris(String judul, String isi) {

        Label labelJudul = new Label(judul);

        labelJudul.setStyle(
            "-fx-font-size: 12px;"
            + "-fx-text-fill: #64748B;"
        );

        Label labelIsi = new Label(isi);

        labelIsi.setStyle(
            "-fx-font-size: 12px;"
            + "-fx-font-weight: bold;"
            + "-fx-text-fill: #243247;"
        );

        labelIsi.setWrapText(true);
        labelIsi.setMaxWidth(210);
        labelIsi.setAlignment(Pos.CENTER_RIGHT);

        Region ruang = new Region();

        HBox.setHgrow(
            ruang,
            Priority.ALWAYS
        );

        HBox baris = new HBox(
            labelJudul,
            ruang,
            labelIsi
        );

        baris.setAlignment(Pos.CENTER_LEFT);
        baris.setSpacing(8);

        return baris;
    }

    // ==========================================
    // FORMAT RUPIAH
    // ==========================================

    private String formatRupiah(double angka) {

        NumberFormat format =
            NumberFormat.getNumberInstance(
                new Locale("id", "ID")
            );

        format.setMaximumFractionDigits(0);

        return "Rp" + format.format(angka);
    }

    // ==========================================
    // RESET FORM
    // ==========================================

    @FXML
    private void handleReset() {

        comboKendaraan.getSelectionModel().clearSelection();
        comboDetail.getSelectionModel().clearSelection();
        tampilkanDetail(false);
        comboGerbangAwal.getSelectionModel().clearSelection();
        comboGerbangTujuan.getSelectionModel().clearSelection();

        txtNomorPolisi.clear();
        txtNomorKartu.clear();
        txtSaldo.clear();
    }

    // ==========================================
    // MEMBUKA HALAMAN RIWAYAT
    // ==========================================

    @FXML
    private void handleBukaRiwayat() {

        try {

            Path lokasiFXML = Path.of(
                "src",
                "main",
                "resources",
                "fxml",
                "Riwayat.fxml"
            );

            FXMLLoader loader = new FXMLLoader(
                lokasiFXML.toUri().toURL()
            );

            Parent root = loader.load();

            Stage stage = (Stage) comboKendaraan
                .getScene()
                .getWindow();

            stage.setScene(new Scene(root));

            stage.setTitle(
                "Riwayat Transaksi - Sistem Tol Jagorawi"
            );

            stage.setWidth(1200);
            stage.setHeight(650);
            stage.centerOnScreen();

        } catch (IOException e) {

            tampilkanPesan(
                Alert.AlertType.ERROR,
                "Error",
                "Halaman riwayat gagal dibuka: "
                + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // ==========================================
    // MENAMPILKAN PESAN
    // ==========================================

    private void tampilkanPesan(
        Alert.AlertType tipe,
        String judul,
        String isi
    ) {

        Alert alert = new Alert(tipe);

        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(isi);

        alert.showAndWait();
    }
}
