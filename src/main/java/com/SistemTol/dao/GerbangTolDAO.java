package com.SistemTol.dao;

import com.SistemTol.model.GerbangTol;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GerbangTolDAO {

    public List<GerbangTol> getAll() {

        List<GerbangTol> daftarGerbang = new ArrayList<>();

        String sql = "SELECT kode, nama FROM gerbang_tol ORDER BY kode";

        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                return daftarGerbang;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    daftarGerbang.add(new GerbangTol(
                        rs.getString("kode"),
                        rs.getString("nama")
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil data gerbang: " + e.getMessage());
        }

        return daftarGerbang;
    }
}
