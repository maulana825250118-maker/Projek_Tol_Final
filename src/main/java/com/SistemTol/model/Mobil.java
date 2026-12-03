package com.SistemTol.model;

public class Mobil extends Kendaraan {
    private String tipe;

    public Mobil(String nomorPolisi, String tipe) {
        super(nomorPolisi);
        this.tipe = tipe;
    }

    public String getTipe() {
        return tipe;
    }

    public void setTipe(String tipe) {
        this.tipe = tipe;
    }

    @Override
    public String getJenis() {
        return "Mobil";
    }

    @Override
    public String getGolongan() {
        return "I";
    }

    @Override
    public double getTarif() {
        return 7500;
    }
}
