package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Urun {
    private final int id;
    private String ad;
    private String kategori;
    private BigDecimal fiyat;

    public Urun(int id, String ad, String kategori, BigDecimal fiyat) {
        this.id = id;
        this.ad = ad;
        this.kategori = kategori;
        this.fiyat = fiyat.setScale(2, RoundingMode.HALF_UP);
    }

    public int getId() {
        return id;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public BigDecimal getFiyat() {
        return fiyat;
    }

    public void setFiyat(BigDecimal fiyat) {
        this.fiyat = fiyat.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return String.format("[%d] %s (%s) - %s TL", id, ad, kategori, fiyat.toPlainString());
    }
}
