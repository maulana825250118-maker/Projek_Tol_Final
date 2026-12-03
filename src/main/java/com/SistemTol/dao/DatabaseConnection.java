package com.SistemTol.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

    // Dibaca dari folder kerja (root proyek), sama seperti App.java membaca FXML
    private static final Path LOKASI_CONFIG = Path.of("config.properties");
    private static final Properties config = muatConfig();

    private static Properties muatConfig() {
        Properties props = new Properties();

        if (Files.exists(LOKASI_CONFIG)) {
            try (InputStream in = Files.newInputStream(LOKASI_CONFIG)) {
                props.load(in);
            } catch (IOException e) {
                System.out.println(
                    "Gagal membaca config.properties: " + e.getMessage()
                );
            }
        }

        return props;
    }

    // Prioritas: environment variable, lalu config.properties
    private static String ambil(String kunci, String envVar) {

        String env = System.getenv(envVar);

        if (env != null && !env.isBlank()) {
            return env;
        }

        return config.getProperty(kunci);
    }

    public static Connection getConnection() {

        String url = ambil("db.url", "DB_URL");
        String user = ambil("db.user", "DB_USER");
        String password = ambil("db.password", "DB_PASSWORD");

        if (url == null || user == null || password == null) {
            System.out.println(
                "Konfigurasi database belum lengkap (config.properties)."
            );
            return null;
        }

        try {
            return DriverManager.getConnection(url, user, password);

        } catch (SQLException e) {
            System.out.println(
                "Koneksi database gagal: " + e.getMessage()
            );
            return null;
        }
    }
}
