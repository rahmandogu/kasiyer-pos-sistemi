import model.Masa;
import model.OdemeTuru;
import model.SatisKaydi;
import model.Siparis;
import model.Urun;
import service.KasiyerServisi;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final int MASA_SAYISI = 8;
    private static final Path SATIS_DOSYASI = Path.of("satis_kayitlari.csv");

    public static void main(String[] args) {
        KasiyerServisi servis = new KasiyerServisi(MASA_SAYISI, SATIS_DOSYASI);
        Scanner scanner = new Scanner(System.in);
        boolean devam = true;

        System.out.println("=== Kafe / Restoran Kasiyer POS Sistemi ===");

        while (devam) {
            System.out.println("\n1. Masalari Goruntule");
            System.out.println("2. Masaya Siparis Ekle");
            System.out.println("3. Masa Detayi / Siparis Iptal");
            System.out.println("4. Hesap Kapat (Odeme Al)");
            System.out.println("5. Menuyu Goruntule / Urun Ekle");
            System.out.println("6. Gun Sonu Z Raporu");
            System.out.println("0. Cikis");
            System.out.print("Seciminiz: ");

            String secim = scanner.nextLine().trim();

            switch (secim) {
                case "1":
                    masalariListele(servis);
                    break;
                case "2":
                    siparisEkleAkisi(servis, scanner);
                    break;
                case "3":
                    masaDetayVeIptalAkisi(servis, scanner);
                    break;
                case "4":
                    hesapKapatAkisi(servis, scanner);
                    break;
                case "5":
                    menuYonetimiAkisi(servis, scanner);
                    break;
                case "6":
                    servis.gunSonuRaporuYazdir();
                    break;
                case "0":
                    devam = false;
                    System.out.println("Kasa oturumu kapatildi.");
                    break;
                default:
                    System.out.println("Gecersiz secim.");
            }
        }

        scanner.close();
    }

    private static void masalariListele(KasiyerServisi servis) {
        System.out.println("\n--- Masa Durumlari ---");
        for (Masa m : servis.getMasalar()) {
            if (m.doluMu()) {
                System.out.printf("Masa %d : DOLU  | Toplam (KDV dahil): %s TL%n",
                        m.getMasaNo(), m.genelToplamHesapla().toPlainString());
            } else {
                System.out.printf("Masa %d : BOS%n", m.getMasaNo());
            }
        }
    }

    private static void siparisEkleAkisi(KasiyerServisi servis, Scanner scanner) {
        Masa masa = masaSec(servis, scanner);
        if (masa == null) {
            return;
        }

        System.out.println("\n--- Menu ---");
        for (Urun u : servis.getMenu()) {
            System.out.println(" " + u);
        }

        int urunId = tamSayiAl(scanner, "Urun ID: ");
        Optional<Urun> urunOpt = servis.urunBul(urunId);
        if (urunOpt.isEmpty()) {
            System.out.println("Urun bulunamadi.");
            return;
        }

        int adet = tamSayiAl(scanner, "Adet: ");
        if (adet <= 0) {
            System.out.println("Adet 0'dan buyuk olmalidir.");
            return;
        }

        masa.siparisEkle(urunOpt.get(), adet);
        System.out.println("Masa " + masa.getMasaNo() + " icin siparis eklendi: "
                + urunOpt.get().getAd() + " x" + adet);
    }

    private static void masaDetayVeIptalAkisi(KasiyerServisi servis, Scanner scanner) {
        Masa masa = masaSec(servis, scanner);
        if (masa == null) {
            return;
        }

        if (!masa.doluMu()) {
            System.out.println("Masa " + masa.getMasaNo() + " su an bos.");
            return;
        }

        System.out.println("\n--- Masa " + masa.getMasaNo() + " Siparisleri ---");
        for (Siparis s : masa.getSiparisler()) {
            System.out.printf(" [%d] %s%n", s.getUrun().getId(), s);
        }
        System.out.printf("Ara Toplam: %s TL | KDV: %s TL | Genel Toplam: %s TL%n",
                masa.araToplamHesapla(), masa.kdvHesapla(), masa.genelToplamHesapla());

        System.out.print("Siparis azaltmak/silmek ister misiniz? (e/h): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("e")) {
            return;
        }

        int urunId = tamSayiAl(scanner, "Iptal edilecek Urun ID: ");
        int miktar = tamSayiAl(scanner, "Dusulecek adet: ");
        if (servis.urunBul(urunId).isPresent() && masa.siparisAzaltVeyaSil(urunId, miktar)) {
            System.out.println("Siparis guncellendi.");
        } else {
            System.out.println("Bu masada belirtilen urun bulunamadi.");
        }
    }

    private static void hesapKapatAkisi(KasiyerServisi servis, Scanner scanner) {
        Masa masa = masaSec(servis, scanner);
        if (masa == null) {
            return;
        }
        if (!masa.doluMu()) {
            System.out.println("Bu masada acik hesap yok.");
            return;
        }

        BigDecimal genelToplam = masa.genelToplamHesapla();
        System.out.printf("Masa %d odenecek tutar (KDV dahil): %s TL%n",
                masa.getMasaNo(), genelToplam.toPlainString());
        System.out.print("Odeme turu (1: Nakit, 2: Kredi Karti): ");
        String turSecim = scanner.nextLine().trim();

        OdemeTuru odemeTuru;
        BigDecimal verilenNakit = null;

        if (turSecim.equals("1")) {
            odemeTuru = OdemeTuru.NAKIT;
            verilenNakit = tutarAl(scanner, "Musteriden alinan nakit tutar (TL): ");
            if (verilenNakit.compareTo(genelToplam) < 0) {
                System.out.println("Alinan tutar toplam hesaptan dusuk. Islem iptal edildi.");
                return;
            }
        } else if (turSecim.equals("2")) {
            odemeTuru = OdemeTuru.KREDI_KARTI;
        } else {
            System.out.println("Gecersiz odeme turu.");
            return;
        }

        // Fis metninde urun satirlari gorunmesi icin masa temizlenmeden once kopya hazirlanir
        Masa fisGorunumu = new Masa(masa.getMasaNo());
        for (Siparis s : masa.getSiparisler()) {
            fisGorunumu.siparisEkle(s.getUrun(), s.getAdet());
        }

        SatisKaydi kayit = servis.hesapKapat(masa, odemeTuru);
        System.out.println(servis.fisMetniOlustur(fisGorunumu, kayit, verilenNakit));
    }

    private static void menuYonetimiAkisi(KasiyerServisi servis, Scanner scanner) {
        System.out.println("\n--- Mevcut Menu ---");
        for (Urun u : servis.getMenu()) {
            System.out.println(" " + u);
        }

        System.out.print("Yeni urun eklemek ister misiniz? (e/h): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("e")) {
            return;
        }

        System.out.print("Urun adi: ");
        String ad = scanner.nextLine().trim();
        System.out.print("Kategori: ");
        String kategori = scanner.nextLine().trim();
        BigDecimal fiyat = tutarAl(scanner, "Fiyat (TL): ");

        if (ad.isEmpty() || fiyat.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Gecersiz urun bilgisi.");
            return;
        }

        Urun yeni = servis.urunEkle(ad, kategori.isEmpty() ? "Diger" : kategori, fiyat);
        System.out.println("Menuye eklendi: " + yeni);
    }

    private static Masa masaSec(KasiyerServisi servis, Scanner scanner) {
        int masaNo = tamSayiAl(scanner, "Masa No (1-" + MASA_SAYISI + "): ");
        Optional<Masa> masaOpt = servis.masaBul(masaNo);
        if (masaOpt.isEmpty()) {
            System.out.println("Gecersiz masa numarasi.");
            return null;
        }
        return masaOpt.get();
    }

    private static int tamSayiAl(Scanner scanner, String mesaj) {
        while (true) {
            System.out.print(mesaj);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Lutfen tam sayi giriniz.");
            }
        }
    }

    private static BigDecimal tutarAl(Scanner scanner, String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String girdi = scanner.nextLine().trim().replace(",", ".");
            try {
                return new BigDecimal(girdi).setScale(2, RoundingMode.HALF_UP);
            } catch (NumberFormatException e) {
                System.out.println("Lutfen gecerli bir tutar giriniz.");
            }
        }
    }
}
