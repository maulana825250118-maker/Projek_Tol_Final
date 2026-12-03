package com.SistemTol.dao;

import com.SistemTol.model.Truk;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Semua method menerima Connection dari pemanggil agar bisa
 * dijalankan dalam satu transaksi database (commit / rollback
 * diatur oleh pemanggil).
 */
public class TrukDAO {

    // Mengembalikan null jika data truk belum ada
    public Integer getRoda(Connection conn, String nomorPolisi)
            throws SQLException {

        String sql = "SELECT roda FROM truk WHERE nomor_polisi = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nomorPolisi);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("roda");
                }
            }
        }

        return null;
    }

    public boolean simpan(Connection conn, Truk truk)
            throws SQLException {

        String sql = "INSERT INTO truk (nomor_polisi, roda) VALUES (?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, truk.getNomorPolisi());
            stmt.setInt(2, truk.getRoda());

            return stmt.executeUpdate() > 0;
        }
    }
}
