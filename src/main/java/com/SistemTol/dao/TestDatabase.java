
package com.SistemTol.dao;

import java.sql.Connection;

public class TestDatabase {

    public static void main(String[] args) {

        Connection conn = DatabaseConnection.getConnection();

        if (conn != null) {
            System.out.println("Koneksi database berhasil!");
            System.out.println("Database: ProjekTol");

            try {
                conn.close();
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }

        } else {
            System.out.println("Koneksi database gagal!");
        }
    }
}
