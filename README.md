# kasiyer-pos-sistemi

Kafe ve restoranlar için konsoldan çalışan basit bir kasiyer uygulaması. 8 masa üzerinden sipariş alınıyor, hesap kapatılıyor ve yapılan satışlar `satis_kayitlari.csv` dosyasında tutuluyor.

Neler var:
- Boş/dolu masa listesi ve masaya ürün ekleme (aynı ürün tekrar eklenirse adedi artar)
- Sipariş azaltma veya iptal etme
- Ara toplam, %10 KDV ve nakit ödemede para üstü hesabı (`BigDecimal`)
- Nakit ya da kart ile hesap kapama ve fiş yazdırma
- Gün sonu Z raporu (program kapanıp açılsa da `satis_kayitlari.csv` dosyasından önceki satışları okur)
- Menüye yeni ürün ekleme

Çalıştırma:
```bash
javac -d out src/model/*.java src/io/*.java src/service/*.java src/Main.java
java -cp out Main
```

**EN:** Console POS app in Java for small cafes. You can open orders on 8 tables, merge repeated items, cancel items, close bills by cash or card with 10% VAT (`BigDecimal`), and check the daily Z-report saved in `satis_kayitlari.csv`.
