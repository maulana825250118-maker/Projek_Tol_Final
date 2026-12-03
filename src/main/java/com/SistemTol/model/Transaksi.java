package com.SistemTol.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

public class Transaksi implements Cetak {
    private String idTransaksi;
    private Kendaraan kendaraan;
    private GerbangTol gerbangAwal;
    private GerbangTol gerbangTujuan;
    private KartuElektronik kartu;
    private Gate gate;
    private double saldoAwal;
    private double tarif;
    private double saldoAkhir;
    private boolean berhasil;
    private String tanggal;

    public Transaksi(Kendaraan kendaraan,
                     GerbangTol gerbangAwal,
                     GerbangTol gerbangTujuan,
                     KartuElektronik kartu) {

        this.idTransaksi = "TRX" +
            UUID.randomUUID().toString()
                .replace("-", "").substring(0, 10).toUpperCase();

        this.kendaraan = kendaraan;
        this.gerbangAwal = gerbangAwal;
        this.gerbangTujuan = gerbangTujuan;
        this.kartu = kartu;

        this.gate = new Gate();

        this.saldoAwal = kartu.getSaldo();

        this.tanggal = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
        );
    }

    public void proses() {

        tarif = kendaraan.getTarif();

        if (kartu.bayar(tarif)) {
            saldoAkhir = kartu.getSaldo();
            berhasil = true;
            gate.buka();
        } else {
            saldoAkhir = saldoAwal;
            berhasil = false;
        }
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(String idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public Kendaraan getKendaraan() {
        return kendaraan;
    }

    public void setKendaraan(Kendaraan kendaraan) {
        this.kendaraan = kendaraan;
    }

    public GerbangTol getGerbangAwal() {
        return gerbangAwal;
    }

    public void setGerbangAwal(GerbangTol gerbangAwal) {
        this.gerbangAwal = gerbangAwal;
    }

    public GerbangTol getGerbangTujuan() {
        return gerbangTujuan;
    }

    public void setGerbangTujuan(GerbangTol gerbangTujuan) {
        this.gerbangTujuan = gerbangTujuan;
    }

    public KartuElektronik getKartu() {
        return kartu;
    }

    public void setKartu(KartuElektronik kartu) {
        this.kartu = kartu;
    }

    public Gate getGate() {
        return gate;
    }

    public void setGate(Gate gate) {
        this.gate = gate;
    }

    public double getSaldoAwal() {
        return saldoAwal;
    }

    public void setSaldoAwal(double saldoAwal) {
        this.saldoAwal = saldoAwal;
    }

    public double getTarif() {
        return tarif;
    }

    public void setTarif(double tarif) {
        this.tarif = tarif;
    }

    public double getSaldoAkhir() {
        return saldoAkhir;
    }

    public void setSaldoAkhir(double saldoAkhir) {
        this.saldoAkhir = saldoAkhir;
    }

    public boolean isBerhasil() {
        return berhasil;
    }

    public void setBerhasil(boolean berhasil) {
        this.berhasil = berhasil;
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    // Mencetak struk teks ke konsol
    @Override
    public void cetak() {
        Locale id = Locale.forLanguageTag("id-ID");

        System.out.println("==================================");
        System.out.println("    STRUK E-TOLL TOL JAGORAWI");
        System.out.println("==================================");
        System.out.println("No. Transaksi : " + idTransaksi);
        System.out.println("Tanggal       : " + tanggal);
        System.out.println("Nomor Polisi  : " + kendaraan.getNomorPolisi());
        System.out.println("Jenis         : " + kendaraan.getJenis()
            + " (Gol. " + kendaraan.getGolongan() + ")");
        System.out.println("Nomor Kartu   : " + kartu.getNomorKartu());
        System.out.println("Gerbang Awal  : " + gerbangAwal.getNama());
        System.out.println("Gerbang Tujuan: " + gerbangTujuan.getNama());
        System.out.println("----------------------------------");
        System.out.println(String.format(id, "Tarif         : Rp%,.0f", tarif));
        System.out.println(String.format(id, "Saldo Awal    : Rp%,.0f", saldoAwal));
        System.out.println(String.format(id, "Saldo Akhir   : Rp%,.0f", saldoAkhir));
        System.out.println("Status        : "
            + (berhasil ? "TRANSAKSI BERHASIL" : "TRANSAKSI GAGAL"));
        System.out.println("==================================");
    }
}
