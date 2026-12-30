# kasiyer-pos-sistemi

Kafe ve restoranlar için masa, sipariş ve hesap takibi yapan Java konsol uygulaması.

## Özellikler
- 8 masa üzerinden dolu/boş durum ve anlık tutar takibi.
- Aynı ürün masaya tekrar eklendiğinde yeni satır açmak yerine mevcut adedi artırır; sipariş azaltma ve iptal destekler.
- Ara toplam, %10 KDV, genel toplam ve nakit ödemede para üstü hesabı (`BigDecimal`).
- Nakit veya kredi kartı ile hesap kapatıldığında fiş çıktısı üretir ve satışı `satis_kayitlari.csv` dosyasına kaydeder.
- Kapanan satışlardan gün sonu Z raporu (nakit/kart kırılımı, KDV ve toplam ciro) çıkarır.
- Çalışırken menüye yeni ürün eklenebilir.

## Derleme ve Çalıştırma
```bash
javac -d out src/model/*.java src/io/*.java src/service/*.java src/Main.java
java -cp out Main
```

## English
Console-based POS and cashier application written in Java. Handles table status, order line-item merging and cancellation, 10% VAT and cash change calculation with `BigDecimal`, receipt formatting, runtime menu additions, and CSV-backed end-of-day Z-reports (`satis_kayitlari.csv`).
