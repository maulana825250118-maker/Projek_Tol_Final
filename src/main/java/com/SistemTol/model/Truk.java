package com.SistemTol.model;

public class Truk extends Kendaraan {
    private int roda;

    public Truk(String nomorPolisi, int roda) {
        super(nomorPolisi);
        this.roda = roda;
    }

    public int getRoda() {
        return roda;
    }

    public void setRoda(int roda) {
        this.roda = roda;
    }

    @Override
    public String getJenis() {
        return "Truk";
    }

    @Override
    public String getGolongan() {
        return "III";
    }

    @Override
    public double getTarif() {
        return 15000;
    }
}
