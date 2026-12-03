package com.SistemTol.dao;

import com.SistemTol.model.Transaksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Menerima Connection dari pemanggil agar bisa dijalankan dalam satu
 * transaksi database (commit / rollback diatur oleh pemanggil).
 */
public class TransaksiDAO {

    public boolean simpan(Connection conn, Transaksi transaksi)
            throws SQLException {

        String sql = "INSERT INTO transaksi "
                + "(id_transaksi, tanggal, nomor_polisi, "
                + "kode_gerbang_awal, kode_gerbang_tujuan, "
                + "nomor_kartu, jenis, tarif, saldo_awal, "
                + "saldo_akhir, berhasil) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        LocalDateTime tanggal = LocalDateTime.parse(
                transaksi.getTanggal(), formatter
        );

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, transaksi.getIdTransaksi());
            stmt.setTimestamp(2, Timestamp.valueOf(tanggal));
            stmt.setString(3,
                    transaksi.getKendaraan().getNomorPolisi());
            stmt.setString(4,
                    transaksi.getGerbangAwal().getKode());
            stmt.setString(5,
                    transaksi.getGerbangTujuan().getKode());
            stmt.setString(6,
                    transaksi.getKartu().getNomorKartu());
            stmt.setString(7,
                    transaksi.getKendaraan().getJenis());
            stmt.setDouble(8, transaksi.getTarif());
            stmt.setDouble(9, transaksi.getSaldoAwal());
            stmt.setDouble(10, transaksi.getSaldoAkhir());
            stmt.setBoolean(11, transaksi.isBerhasil());

            int hasil = stmt.executeUpdate();

            System.out.println("Transaksi tersimpan: " + hasil);

            return hasil > 0;
        }
    }
}
