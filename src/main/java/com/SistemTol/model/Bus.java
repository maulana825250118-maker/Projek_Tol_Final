package com.SistemTol.model;

public class Bus extends Kendaraan {
    private String rute;

    public Bus(String nomorPolisi, String rute) {
        super(nomorPolisi);
        this.rute = rute;
    }

    public String getRute() {
        return rute;
    }

    public void setRute(String rute) {
        this.rute = rute;
    }

    @Override
    public String getJenis() {
        return "Bus";
    }

    @Override
    public String getGolongan() {
        return "II";
    }

    @Override
    public double getTarif() {
        return 12000;
    }
}
