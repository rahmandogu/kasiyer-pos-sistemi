package service;

import io.SatisDosyaYoneticisi;
import model.Masa;
import model.OdemeTuru;
import model.SatisKaydi;
import model.Siparis;
import model.Urun;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class KasiyerServisi {
    private final List<Masa> masalar;
    private final List<Urun> menu;
    private final List<SatisKaydi> satisGecmisi;
    private final Path satisDosyasi;
    private int sonrakiUrunId = 1;
    private int fisSayaci;

    public KasiyerServisi(int masaSayisi, Path satisDosyasi) {
        this.satisDosyasi = satisDosyasi;
        this.masalar = new ArrayList<>();
        this.menu = new ArrayList<>();

        for (int i = 1; i <= masaSayisi; i++) {
            masalar.add(new Masa(i));
        }

        varsayilanMenuyuYukle();
        this.satisGecmisi = SatisDosyaYoneticisi.satisKayitlariniOku(satisDosyasi);
        this.fisSayaci = satisGecmisi.size() + 1;
    }

    private void varsayilanMenuyuYukle() {
        menu.add(new Urun(sonrakiUrunId++, "Turk Kahvesi", "Sicak Icecek", new BigDecimal("65.00")));
        menu.add(new Urun(sonrakiUrunId++, "Filtre Kahve", "Sicak Icecek", new BigDecimal("85.00")));
        menu.add(new Urun(sonrakiUrunId++, "Latte", "Sicak Icecek", new BigDecimal("105.00")));
        menu.add(new Urun(sonrakiUrunId++, "Cay", "Sicak Icecek", new BigDecimal("30.00")));
        menu.add(new Urun(sonrakiUrunId++, "Limonata", "Soguk Icecek", new BigDecimal("90.00")));
        menu.add(new Urun(sonrakiUrunId++, "Cheesecake", "Tatli", new BigDecimal("155.00")));
        menu.add(new Urun(sonrakiUrunId++, "Tost", "Yiyecek", new BigDecimal("120.00")));
        menu.add(new Urun(sonrakiUrunId++, "Sandvic", "Yiyecek", new BigDecimal("140.00")));
    }

    public Urun urunEkle(String ad, String kategori, BigDecimal fiyat) {
        Urun urun = new Urun(sonrakiUrunId++, ad, kategori, fiyat);
        menu.add(urun);
        return urun;
    }

    public List<Urun> getMenu() {
        return Collections.unmodifiableList(menu);
    }

    public List<Masa> getMasalar() {
        return Collections.unmodifiableList(masalar);
    }

    public Optional<Masa> masaBul(int masaNo) {
        if (masaNo < 1 || masaNo > masalar.size()) {
            return Optional.empty();
        }
        return Optional.of(masalar.get(masaNo - 1));
    }

    public Optional<Urun> urunBul(int urunId) {
        for (Urun u : menu) {
            if (u.getId() == urunId) {
                return Optional.of(u);
            }
        }
        return Optional.empty();
    }

    public SatisKaydi hesapKapat(Masa masa, OdemeTuru odemeTuru) {
        if (!masa.doluMu()) {
            throw new IllegalStateException("Bos masanin hesabi kapatilamaz.");
        }

        BigDecimal araToplam = masa.araToplamHesapla();
        BigDecimal kdv = masa.kdvHesapla();
        BigDecimal genelToplam = masa.genelToplamHesapla();
        String fisNo = String.format("FIS-%04d", fisSayaci++);

        SatisKaydi kayit = new SatisKaydi(
                fisNo,
                masa.getMasaNo(),
                LocalDateTime.now(),
                odemeTuru,
                araToplam,
                kdv,
                genelToplam
        );

        satisGecmisi.add(kayit);
        SatisDosyaYoneticisi.satisKaydiEkle(satisDosyasi, kayit);
        masa.siparisleriTemizle();
        return kayit;
    }

    public String fisMetniOlustur(Masa masa, SatisKaydi kayit, BigDecimal verilenNakit) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n================ SATIS FISI ================\n");
        sb.append("Fis No     : ").append(kayit.getFisNo()).append("\n");
        sb.append("Masa No    : ").append(kayit.getMasaNo()).append("\n");
        sb.append("Odeme Turu : ").append(kayit.getOdemeTuru().getEtiket()).append("\n");
        sb.append("--------------------------------------------\n");
        for (Siparis s : masa.getSiparisler()) {
            sb.append(String.format("  %-22s x%-3d %10s TL%n",
                    s.getUrun().getAd(), s.getAdet(), s.getToplamFiyat().toPlainString()));
        }
        sb.append("--------------------------------------------\n");
        sb.append(String.format("Ara Toplam : %s TL%n", kayit.getAraToplam().toPlainString()));
        sb.append(String.format("KDV (%%10)  : %s TL%n", kayit.getKdv().toPlainString()));
        sb.append(String.format("GENEL TOPLAM: %s TL%n", kayit.getGenelToplam().toPlainString()));
        if (verilenNakit != null) {
            BigDecimal paraUstu = verilenNakit.subtract(kayit.getGenelToplam()).setScale(2, RoundingMode.HALF_UP);
            sb.append(String.format("Alinan Nakit: %s TL | Para Ustu: %s TL%n",
                    verilenNakit.toPlainString(), paraUstu.toPlainString()));
        }
        sb.append("============================================\n");
        return sb.toString();
    }

    public void gunSonuRaporuYazdir() {
        BigDecimal nakitToplam = BigDecimal.ZERO;
        BigDecimal kartToplam = BigDecimal.ZERO;
        BigDecimal toplamKdv = BigDecimal.ZERO;

        for (SatisKaydi k : satisGecmisi) {
            if (k.getOdemeTuru() == OdemeTuru.NAKIT) {
                nakitToplam = nakitToplam.add(k.getGenelToplam());
            } else {
                kartToplam = kartToplam.add(k.getGenelToplam());
            }
            toplamKdv = toplamKdv.add(k.getKdv());
        }

        BigDecimal genelCiro = nakitToplam.add(kartToplam).setScale(2, RoundingMode.HALF_UP);

        System.out.println("\n============= GUN SONU Z RAPORU =============");
        System.out.println("Kesilen Fis Sayisi : " + satisGecmisi.size());
        System.out.println("Nakit Tahsilat     : " + nakitToplam.setScale(2, RoundingMode.HALF_UP) + " TL");
        System.out.println("Kredi Karti        : " + kartToplam.setScale(2, RoundingMode.HALF_UP) + " TL");
        System.out.println("Toplam KDV (%10)   : " + toplamKdv.setScale(2, RoundingMode.HALF_UP) + " TL");
        System.out.println("Toplam Ciro        : " + genelCiro + " TL");
        System.out.println("=============================================");
    }
}
