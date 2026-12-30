package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SatisKaydi {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String fisNo;
    private final int masaNo;
    private final LocalDateTime tarih;
    private final OdemeTuru odemeTuru;
    private final BigDecimal araToplam;
    private final BigDecimal kdv;
    private final BigDecimal genelToplam;

    public SatisKaydi(String fisNo, int masaNo, LocalDateTime tarih, OdemeTuru odemeTuru,
                      BigDecimal araToplam, BigDecimal kdv, BigDecimal genelToplam) {
        this.fisNo = fisNo;
        this.masaNo = masaNo;
        this.tarih = tarih;
        this.odemeTuru = odemeTuru;
        this.araToplam = araToplam;
        this.kdv = kdv;
        this.genelToplam = genelToplam;
    }

    public String getFisNo() {
        return fisNo;
    }

    public int getMasaNo() {
        return masaNo;
    }

    public LocalDateTime getTarih() {
        return tarih;
    }

    public OdemeTuru getOdemeTuru() {
        return odemeTuru;
    }

    public BigDecimal getAraToplam() {
        return araToplam;
    }

    public BigDecimal getKdv() {
        return kdv;
    }

    public BigDecimal getGenelToplam() {
        return genelToplam;
    }

    public String toCsvSatiri() {
        return fisNo + "," + masaNo + "," + tarih.format(FORMAT) + "," + odemeTuru.name() + ","
                + araToplam.toPlainString() + "," + kdv.toPlainString() + "," + genelToplam.toPlainString();
    }

    public static SatisKaydi csvdenOku(String satir) {
        String[] p = satir.split(",");
        if (p.length < 7) {
            return null;
        }
        return new SatisKaydi(
                p[0].trim(),
                Integer.parseInt(p[1].trim()),
                LocalDateTime.parse(p[2].trim(), FORMAT),
                OdemeTuru.valueOf(p[3].trim()),
                new BigDecimal(p[4].trim()),
                new BigDecimal(p[5].trim()),
                new BigDecimal(p[6].trim())
        );
    }
}
