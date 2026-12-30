package io;

import model.SatisKaydi;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class SatisDosyaYoneticisi {
    private static final String BASLIK = "fisNo,masaNo,tarih,odemeTuru,araToplam,kdv,genelToplam";

    public static List<SatisKaydi> satisKayitlariniOku(Path dosyaYolu) {
        List<SatisKaydi> liste = new ArrayList<>();
        if (!Files.exists(dosyaYolu)) {
            return liste;
        }

        try (BufferedReader br = Files.newBufferedReader(dosyaYolu, StandardCharsets.UTF_8)) {
            String satir;
            boolean ilkSatir = true;
            while ((satir = br.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }
                if (ilkSatir && satir.startsWith("fisNo,")) {
                    ilkSatir = false;
                    continue;
                }
                ilkSatir = false;
                try {
                    SatisKaydi kayit = SatisKaydi.csvdenOku(satir);
                    if (kayit != null) {
                        liste.add(kayit);
                    }
                } catch (RuntimeException e) {
                    System.err.println("Bozuk satis kaydi atlandi: " + satir);
                }
            }
        } catch (IOException e) {
            System.err.println("Satis kayitlari okunamadi: " + e.getMessage());
        }
        return liste;
    }

    public static void satisKaydiEkle(Path dosyaYolu, SatisKaydi kayit) {
        try {
            boolean yeniDosya = !Files.exists(dosyaYolu) || Files.size(dosyaYolu) == 0;
            StringBuilder sb = new StringBuilder();
            if (yeniDosya) {
                sb.append(BASLIK).append(System.lineSeparator());
            }
            sb.append(kayit.toCsvSatiri()).append(System.lineSeparator());

            Files.writeString(
                    dosyaYolu,
                    sb.toString(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.err.println("Satis kaydi yazilamadi: " + e.getMessage());
        }
    }
}
