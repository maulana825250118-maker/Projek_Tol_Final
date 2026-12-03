
package com.SistemTol.dao;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class RiwayatTransaksiDAO {

    public ObservableList<String[]> getSemuaTransaksi() {

        ObservableList<String[]> data =
                FXCollections.observableArrayList();

        String sql = """
            SELECT
                t.id_transaksi,
                t.tanggal,
                t.nomor_polisi,
                t.jenis,
                ga.nama AS gerbang_awal,
                gt.nama AS gerbang_tujuan,
                t.nomor_kartu,
                t.tarif,
                t.saldo_awal,
                t.saldo_akhir,
                t.berhasil
            FROM transaksi t
            JOIN gerbang_tol ga
                ON t.kode_gerbang_awal = ga.kode
            JOIN gerbang_tol gt
                ON t.kode_gerbang_tujuan = gt.kode
            ORDER BY t.tanggal DESC
            """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                System.out.println("Koneksi database gagal.");
                return data;
            }

            try (PreparedStatement stmt =
                         conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    String[] transaksi = {
                        rs.getString("id_transaksi"),
                        rs.getString("tanggal"),
                        rs.getString("nomor_polisi"),
                        rs.getString("jenis"),
                        rs.getString("gerbang_awal"),
                        rs.getString("gerbang_tujuan"),
                        rs.getString("nomor_kartu"),
                        rs.getString("tarif"),
                        rs.getString("saldo_awal"),
                        rs.getString("saldo_akhir"),
                        rs.getBoolean("berhasil")
                            ? "Berhasil" : "Gagal"
                    };

                    data.add(transaksi);
                }
            }

        } catch (SQLException e) {
            System.out.println(
                "Gagal mengambil riwayat transaksi: "
                + e.getMessage()
            );
            e.printStackTrace();
        }

        return data;
    }

    // MENGHAPUS TRANSAKSI BERDASARKAN ID
    public boolean hapus(String idTransaksi) {

        String sql =
            "DELETE FROM transaksi WHERE id_transaksi = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                System.out.println("Koneksi database gagal.");
                return false;
            }

            try (PreparedStatement stmt =
                    conn.prepareStatement(sql)) {

                stmt.setString(1, idTransaksi);

                return stmt.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println(
                "Gagal menghapus transaksi: " + e.getMessage()
            );
            e.printStackTrace();
            return false;
        }
    }
}
