package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Siparis {
    private final Urun urun;
    private int adet;

    public Siparis(Urun urun, int adet) {
        if (adet <= 0) {
            throw new IllegalArgumentException("Siparis adedi 0'dan buyuk olmalidir.");
        }
        this.urun = urun;
        this.adet = adet;
    }

    public Urun getUrun() {
        return urun;
    }

    public int getAdet() {
        return adet;
    }

    public void adetEkle(int miktar) {
        if (miktar > 0) {
            this.adet += miktar;
        }
    }

    public void adetAzalt(int miktar) {
        if (miktar > 0) {
            this.adet = Math.max(0, this.adet - miktar);
        }
    }

    public BigDecimal getToplamFiyat() {
        return urun.getFiyat()
                .multiply(BigDecimal.valueOf(adet))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return String.format("%s x %d = %s TL", urun.getAd(), adet, getToplamFiyat().toPlainString());
    }
}
