package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class Masa {
    // Yeme-icme hizmetleri icin KDV orani (%10)
    public static final BigDecimal KDV_ORANI = new BigDecimal("0.10");

    private final int masaNo;
    private final List<Siparis> siparisler;

    public Masa(int masaNo) {
        this.masaNo = masaNo;
        this.siparisler = new ArrayList<>();
    }

    public int getMasaNo() {
        return masaNo;
    }

    public boolean doluMu() {
        return !siparisler.isEmpty();
    }

    public List<Siparis> getSiparisler() {
        return Collections.unmodifiableList(siparisler);
    }

    // Ayni urun masada zaten varsa yeni satir acmak yerine adedini artir
    public void siparisEkle(Urun urun, int adet) {
        for (Siparis s : siparisler) {
            if (s.getUrun().getId() == urun.getId()) {
                s.adetEkle(adet);
                return;
            }
        }
        siparisler.add(new Siparis(urun, adet));
    }

    public boolean siparisAzaltVeyaSil(int urunId, int miktar) {
        Iterator<Siparis> it = siparisler.iterator();
        while (it.hasNext()) {
            Siparis s = it.next();
            if (s.getUrun().getId() == urunId) {
                s.adetAzalt(miktar);
                if (s.getAdet() == 0) {
                    it.remove();
                }
                return true;
            }
        }
        return false;
    }

    public BigDecimal araToplamHesapla() {
        BigDecimal toplam = BigDecimal.ZERO;
        for (Siparis s : siparisler) {
            toplam = toplam.add(s.getToplamFiyat());
        }
        return toplam.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal kdvHesapla() {
        return araToplamHesapla().multiply(KDV_ORANI).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal genelToplamHesapla() {
        return araToplamHesapla().add(kdvHesapla()).setScale(2, RoundingMode.HALF_UP);
    }

    public void siparisleriTemizle() {
        siparisler.clear();
    }
}
