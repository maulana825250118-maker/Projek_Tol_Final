package com.SistemTol.dao;

import com.SistemTol.model.KartuElektronik;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Semua method menerima Connection dari pemanggil agar bisa
 * dijalankan dalam satu transaksi database (commit / rollback
 * diatur oleh pemanggil).
 */
public class KartuElektronikDAO {

    public boolean sudahAda(Connection conn, String nomorKartu)
            throws SQLException {

        String sql = "SELECT 1 FROM kartu_elektronik WHERE nomor_kartu = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nomorKartu);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Mengembalikan -1 jika kartu tidak ditemukan
    public double getSaldo(Connection conn, String nomorKartu)
            throws SQLException {

        String sql = "SELECT saldo FROM kartu_elektronik WHERE nomor_kartu = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nomorKartu);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("saldo");
                }
            }
        }

        return -1;
    }

    public boolean simpan(Connection conn, KartuElektronik kartu)
            throws SQLException {

        String sql = "INSERT INTO kartu_elektronik (nomor_kartu, saldo) VALUES (?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, kartu.getNomorKartu());
            stmt.setDouble(2, kartu.getSaldo());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateSaldo(Connection conn, String nomorKartu, double saldo)
            throws SQLException {

        String sql = "UPDATE kartu_elektronik SET saldo = ? WHERE nomor_kartu = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, saldo);
            stmt.setString(2, nomorKartu);

            return stmt.executeUpdate() > 0;
        }
    }
}
