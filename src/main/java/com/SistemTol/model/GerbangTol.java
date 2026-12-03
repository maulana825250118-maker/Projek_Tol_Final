package com.SistemTol.model;

public class GerbangTol {
    private String kode;
    private String nama;

    public GerbangTol(String kode, String nama) {
        this.kode = kode;
        this.nama = nama;
    }

    public boolean isValid() {
        return kode != null && !kode.isBlank()
            && nama != null && !nama.isBlank();
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    // Dipakai sebagai teks pilihan di ComboBox
    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
