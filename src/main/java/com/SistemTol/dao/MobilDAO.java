package com.SistemTol.dao;

import com.SistemTol.model.Mobil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Semua method menerima Connection dari pemanggil agar bisa
 * dijalankan dalam satu transaksi database (commit / rollback
 * diatur oleh pemanggil).
 */
public class MobilDAO {

    // Mengembalikan null jika data mobil belum ada
    public String getTipe(Connection conn, String nomorPolisi)
            throws SQLException {

        String sql = "SELECT tipe FROM mobil WHERE nomor_polisi = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nomorPolisi);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("tipe");
                }
            }
        }

        return null;
    }

    public boolean simpan(Connection conn, Mobil mobil)
            throws SQLException {

        String sql = "INSERT INTO mobil (nomor_polisi, tipe) VALUES (?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, mobil.getNomorPolisi());
            stmt.setString(2, mobil.getTipe());

            return stmt.executeUpdate() > 0;
        }
    }
}
