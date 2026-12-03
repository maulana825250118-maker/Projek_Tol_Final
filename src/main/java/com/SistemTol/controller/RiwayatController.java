
package com.SistemTol.controller;

import com.SistemTol.dao.RiwayatTransaksiDAO;

import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class RiwayatController {

    @FXML private TableView<String[]> tabelRiwayat;
    @FXML private TextField txtCari;

    @FXML private TableColumn<String[], String> colId;
    @FXML private TableColumn<String[], String> colTanggal;
    @FXML private TableColumn<String[], String> colPolisi;
    @FXML private TableColumn<String[], String> colJenis;
    @FXML private TableColumn<String[], String> colGerbangAwal;
    @FXML private TableColumn<String[], String> colGerbangTujuan;
    @FXML private TableColumn<String[], String> colKartu;
    @FXML private TableColumn<String[], String> colTarif;
    @FXML private TableColumn<String[], String> colSaldoAwal;
    @FXML private TableColumn<String[], String> colSaldoAkhir;
    @FXML private TableColumn<String[], String> colStatus;

    private final RiwayatTransaksiDAO dao =
            new RiwayatTransaksiDAO();

    private FilteredList<String[]> dataFilter;

    @FXML
    public void initialize() {

        colId.setCellValueFactory(
            data -> new ReadOnlyStringWrapper(data.getValue()[0])
        );

        colTanggal.setCellValueFactory(
            data -> new ReadOnlyStringWrapper(data.getValue()[1])
        );

        colPolisi.setCellValueFactory(
            data -> new ReadOnlyStringWrapper(data.getValue()[2])
        );

        colJenis.setCellValueFactory(
            data -> new ReadOnlyStringWrapper(data.getValue()[3])
        );

        colGerbangAwal.setCellValueFactory(
            data -> new ReadOnlyStringWrapper(data.getValue()[4])
        );

        colGerbangTujuan.setCellValueFactory(
            data -> new ReadOnlyStringWrapper(data.getValue()[5])
        );

        colKartu.setCellValueFactory(
            data -> new ReadOnlyStringWrapper(data.getValue()[6])
        );

        colTarif.setCellValueFactory(
            data -> new ReadOnlyStringWrapper(
                formatRupiah(data.getValue()[7])
            )
        );

        colSaldoAwal.setCellValueFactory(
            data -> new ReadOnlyStringWrapper(
                formatRupiah(data.getValue()[8])
            )
        );

        colSaldoAkhir.setCellValueFactory(
            data -> new ReadOnlyStringWrapper(
                formatRupiah(data.getValue()[9])
            )
        );

        colStatus.setCellValueFactory(
            data -> new ReadOnlyStringWrapper(data.getValue()[10])
        );

        muatData();
    }

    // FORMAT RUPIAH
    private String formatRupiah(String angka) {

        try {
            double nilai = Double.parseDouble(angka);

            NumberFormat format =
                NumberFormat.getNumberInstance(
                    new Locale("id", "ID")
                );

            format.setMaximumFractionDigits(0);

            return "Rp" + format.format(nilai);

        } catch (NumberFormatException e) {
            return angka;
        }
    }

    // MEMUAT DATA TRANSAKSI
    @FXML
    private void muatData() {

        ObservableList<String[]> data =
                dao.getSemuaTransaksi();

        dataFilter = new FilteredList<>(
            data,
            transaksi -> cocokDenganPencarian(transaksi)
        );

        tabelRiwayat.setItems(dataFilter);
    }

    // PENCARIAN NOMOR POLISI
    private boolean cocokDenganPencarian(String[] transaksi) {

        String kataKunci = txtCari.getText()
                .trim()
                .toLowerCase();

        if (kataKunci.isEmpty()) {
            return true;
        }

        return transaksi[2]
                .toLowerCase()
                .contains(kataKunci);
    }

    @FXML
    private void handleCari() {

        dataFilter.setPredicate(
            transaksi -> cocokDenganPencarian(transaksi)
        );
    }

    // MENGHAPUS TRANSAKSI
    @FXML
    private void handleHapus() {

        String[] transaksiDipilih =
            tabelRiwayat.getSelectionModel().getSelectedItem();

        if (transaksiDipilih == null) {

            tampilkanPesan(
                Alert.AlertType.WARNING,
                "Peringatan",
                "Pilih transaksi yang ingin dihapus terlebih dahulu."
            );

            return;
        }

        String idTransaksi = transaksiDipilih[0];

        Alert konfirmasi = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        konfirmasi.setTitle("Konfirmasi Hapus");
        konfirmasi.setHeaderText("Hapus Transaksi?");
        konfirmasi.setContentText(
            "Apakah Anda yakin ingin menghapus transaksi "
            + idTransaksi + "?"
        );

        Optional<ButtonType> hasil =
            konfirmasi.showAndWait();

        if (hasil.isPresent() &&
            hasil.get() == ButtonType.OK) {

            boolean berhasil = dao.hapus(idTransaksi);

            if (berhasil) {

                muatData();

                tampilkanPesan(
                    Alert.AlertType.INFORMATION,
                    "Berhasil",
                    "Transaksi berhasil dihapus."
                );

            } else {

                tampilkanPesan(
                    Alert.AlertType.ERROR,
                    "Gagal",
                    "Transaksi gagal dihapus dari database."
                );
            }
        }
    }

    // KEMBALI KE HALAMAN UTAMA
    @FXML
    private void handleKembali() {

        try {

            Path lokasiFXML = Path.of(
                "src",
                "main",
                "resources",
                "fxml",
                "Main.fxml"
            );

            FXMLLoader loader = new FXMLLoader(
                lokasiFXML.toUri().toURL()
            );

            Parent root = loader.load();

            Stage stage = (Stage) tabelRiwayat
                .getScene()
                .getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Sistem Tol Jagorawi");
            stage.setWidth(600);
            stage.setHeight(750);
            stage.centerOnScreen();

        } catch (IOException e) {

            tampilkanPesan(
                Alert.AlertType.ERROR,
                "Error",
                "Gagal kembali: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // MENAMPILKAN PESAN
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
