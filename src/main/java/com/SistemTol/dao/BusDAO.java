package com.SistemTol.dao;

import com.SistemTol.model.Bus;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Semua method menerima Connection dari pemanggil agar bisa
 * dijalankan dalam satu transaksi database (commit / rollback
 * diatur oleh pemanggil).
 */
public class BusDAO {

    // Mengembalikan null jika data bus belum ada
    public String getRute(Connection conn, String nomorPolisi)
            throws SQLException {

        String sql = "SELECT rute FROM bus WHERE nomor_polisi = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nomorPolisi);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("rute");
                }
            }
        }

        return null;
    }

    public boolean simpan(Connection conn, Bus bus)
            throws SQLException {

        String sql = "INSERT INTO bus (nomor_polisi, rute) VALUES (?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, bus.getNomorPolisi());
            stmt.setString(2, bus.getRute());

            return stmt.executeUpdate() > 0;
        }
    }
}
