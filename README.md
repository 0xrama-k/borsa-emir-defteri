# Borsa Emir Defteri Sistemi

Bu proje, BMT210 Veri Yapıları dersi için hazırlanmış Java 17 tabanlı bir konsol ve Swing arayüz uygulamasıdır. Sistem; alış/satış limit emirlerini, otomatik emir eşleştirmeyi, emir iptalini, işlem geçmişini, raporları ve veri yapısı performans karşılaştırmalarını içerir.

## Çalıştırma

Proje kök dizininden derleyin:

```powershell
javac -encoding UTF-8 -d out src\main\java\model\*.java src\main\java\service\*.java src\main\java\util\*.java src\main\java\ui\*.java src\main\java\Main.java src\main\java\GuiMain.java
```

Konsol uygulamasını çalıştırın:

```powershell
java -cp out Main
```

Swing arayüzünü çalıştırın:

```powershell
java -cp out GuiMain
```

Bağımsız veri yapısı performans ölçüm testini çalıştırın:

```powershell
java -cp out service.DataStructureBenchmarkService
```

## Menü

- `1` Alış Emri Ekle
- `2` Satış Emri Ekle
- `3` Emir Defterini Göster
- `4` ID ile Emir Ara
- `5` Emir İptal Et
- `6` İşlem Geçmişini Göster
- `7` En İyi Alış / En İyi Satış
- `8` Fiyat Seviyesi Özetini Göster
- `9` Performans Testini Çalıştır
- `10` Örnek Verileri Yükle
- `11` Piyasa Özetini Göster
- `12` Kullanıcı İşlem Grafını Göster
- `0` Çıkış

## Swing Arayüzü

Proje ayrıca `src/main/java/ui/OrderBookFrame.java` dosyasında Java Swing arayüzü içerir. Arayüz; emir girişi, alış/satış emir tabloları, işlem geçmişi, arama, iptal, örnek veri yükleme, fiyat seviyesi raporları, en iyi alış/satış, piyasa özeti ve kullanıcı işlem grafı özelliklerini destekler.

## Kullanılan Veri Yapıları

- `PriorityQueue`: alış ve satış emirlerini fiyat-zaman önceliğine göre tutar.
- `HashMap`: emir ID ile hızlı emir erişimi sağlar.
- `LinkedList`: gerçekleşen işlemleri kronolojik sırada saklar.
- `Stack`: eklenen ve iptal edilen son aksiyonları tutar.
- `ArrayList`: anlık görüntüler, örnek veri ve performans test verileri için kullanılır.
- `Set`: benzersiz kullanıcıları ve hisse sembollerini tutar.
- `TreeMap`: fiyat seviyelerini sembole göre sıralı biçimde saklar.
- `Map<String, Map<String, Integer>>`: kullanıcılar arasındaki işlem ilişkisini graf benzeri yapıda gösterir.

## Eşleştirme Kuralları

Bir alış emri, alış fiyatı satış fiyatına eşit veya daha yüksekse satış emriyle eşleşebilir. Miktarlar farklıysa küçük olan miktar kadar işlem gerçekleşir ve kalan miktar emir defterinde aktif kalır. İşlem fiyatı, defterde bekleyen emrin fiyatına göre belirlenir.
