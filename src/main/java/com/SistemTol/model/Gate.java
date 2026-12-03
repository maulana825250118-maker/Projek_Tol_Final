package com.SistemTol.model;

public class Gate {
    private String status = "Tertutup";

    public void buka() {
        status = "Terbuka";
        System.out.println("Gerbang tol terbuka.");
    }

    public void tutup() {
        status = "Tertutup";
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
