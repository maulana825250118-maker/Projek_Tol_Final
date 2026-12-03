package com.SistemTol.dao;

import com.SistemTol.model.Kendaraan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Semua method menerima Connection dari pemanggil agar bisa
 * dijalankan dalam satu transaksi database (commit / rollback
 * diatur oleh pemanggil).
 */
public class KendaraanDAO {

    public boolean sudahAda(Connection conn, String nomorPolisi)
            throws SQLException {

        String sql = "SELECT 1 FROM kendaraan WHERE nomor_polisi = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nomorPolisi);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean simpan(Connection conn, Kendaraan kendaraan)
            throws SQLException {

        String sql = "INSERT INTO kendaraan "
                   + "(nomor_polisi, jenis, golongan) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, kendaraan.getNomorPolisi());
            stmt.setString(2, kendaraan.getJenis());
            stmt.setString(3, kendaraan.getGolongan());

            return stmt.executeUpdate() > 0;
        }
    }

    public String getJenis(Connection conn, String nomorPolisi)
            throws SQLException {

        String sql = "SELECT jenis FROM kendaraan WHERE nomor_polisi = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nomorPolisi);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("jenis");
                }
            }
        }

        return null;
    }
}
