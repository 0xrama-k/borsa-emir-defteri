# Borsa Emir Defteri Sistemi Veri Yapısı Karşılaştırma Raporu

## 1. Amaç

Bu rapor, Borsa Emir Defteri Sistemi projesinde kullanılan veri yapılarının performans, erişim hızı, ekleme/iptal verimliliği, sıralama ve raporlama üzerindeki etkisini incelemek için hazırlanmıştır. Emir defteri probleminde fiyat-zaman önceliği, hızlı emir arama, iptal, işlem geçmişi ve fiyat seviyesi özeti birlikte desteklenmelidir.

## 2. Projede Kullanılan Veri Yapıları

| Veri yapısı | Projedeki kullanım | Kullanılma nedeni |
|---|---|---|
| PriorityQueue / Heap | Alış ve satış emirlerini fiyat-zaman önceliğiyle saklar. | En iyi alış veya satış emrine hızlı erişim sağlar. |
| HashMap | Emir ID ile emir eşlemesini tutar. | Arama ve iptal işlemlerini hızlı yapar. |
| LinkedList | İşlem geçmişini kronolojik sırada saklar. | Yeni işlemler sona kolay eklenir. |
| Stack | Son aksiyonları tutar. | Son yapılan işlem önce erişilir. |
| ArrayList / Dizi | Örnek veri, tablo görüntüleri ve performans ölçümü için kullanılır. | Basit depolama ve karşılaştırma için uygundur. |
| Set | Benzersiz kullanıcıları ve sembolleri tutar. | Tekrarları engeller. |
| TreeMap | Fiyat seviyelerini sıralı tutar. | Sıralı fiyat raporu üretir. |
| Graf benzeri Map | Kullanıcılar arası işlem ilişkisini tutar. | Alıcı-satıcı bağlantılarını gösterir. |

## 3. Veri Yapısı - Problem İlişkisi

`PriorityQueue`, emir defterinde en iyi fiyatlı emre hızlı erişmek için uygundur. `HashMap`, emir numarasıyla doğrudan erişim sağlar. `LinkedList`, gerçekleşen işlemlerin doğal zaman sırasını korur. `Stack`, son aksiyonları LIFO mantığıyla saklar. `Set`, kullanıcı ve sembol tekrarlarını önler. `TreeMap`, fiyat seviyelerini otomatik olarak sıralı tutar. Graf benzeri yapı ise hangi kullanıcının kimle işlem yaptığını gösterir.

## 4. Alternatif Veri Yapılarıyla Karşılaştırma

Basit bir çözümde tüm emirler tek bir `ArrayList` içinde tutulabilir. Bu yaklaşım ham ekleme için hızlıdır; ancak arama, iptal, en iyi emir bulma ve fiyat seviyesi raporu için listeyi baştan sona taramak gerekir. İyileştirilmiş yaklaşımda `PriorityQueue`, `HashMap`, `Set` ve `TreeMap` birlikte kullanıldığı için sonraki işlemler daha verimli hale gelir.

## 5. Karmaşıklık Analizi

| İşlem | İyileştirilmiş yapı | Basit yapı |
|---|---|---|
| Emir ID ile arama | HashMap: ortalama O(1) | ArrayList: O(n) |
| En iyi alış / satış | PriorityQueue peek: O(1), poll: O(log n) | ArrayList tarama: O(n) |
| Emir ekleme | PriorityQueue insert: O(log n) | ArrayList add: amortize O(1) |
| Emir iptal | HashMap O(1) + tembel silme | ArrayList tarama: O(n) |
| Fiyat seviyesi özeti | TreeMap update: O(log n) | Gruplama + sıralama: O(n log n) |
| Benzersiz kullanıcı/sembol | HashSet: ortalama O(1) | ArrayList contains: O(n) |
| İşlem geçmişi ekleme | LinkedList addLast: O(1) | ArrayList add: amortize O(1) |

## 6. Performans Testleri

Testler bağımsız `DataStructureBenchmarkService` sınıfıyla çalıştırılmıştır. Ana menüye yeni seçenek eklenmemiştir.

### 100 Emir

| İşlem | İyileştirilmiş Ortalama (ns) | Basit Ortalama (ns) |
|---|---:|---:|
| Emir ekleme | 19430775 | 668450 |
| ID ile emir arama | 5550 | 11487 |
| Emir iptali | 350725 | 24162 |
| En iyi alış / satış erişimi | 10987 | 1542975 |
| Fiyat seviyesi özeti | 1650 | 344112 |

### 1000 Emir

| İşlem | İyileştirilmiş Ortalama (ns) | Basit Ortalama (ns) |
|---|---:|---:|
| Emir ekleme | 7443000 | 290975 |
| ID ile emir arama | 23800 | 65512 |
| Emir iptali | 70275 | 62200 |
| En iyi alış / satış erişimi | 6600 | 248912 |
| Fiyat seviyesi özeti | 1325 | 1104300 |

### 10000 Emir

| İşlem | İyileştirilmiş Ortalama (ns) | Basit Ortalama (ns) |
|---|---:|---:|
| Emir ekleme | 799153437 | 2661000 |
| ID ile emir arama | 14475 | 756150 |
| Emir iptali | 83237 | 360187 |
| En iyi alış / satış erişimi | 15775 | 1185825 |
| Fiyat seviyesi özeti | 3625 | 7966100 |

## 7. Sonuçların Yorumlanması

`HashMap`, büyük veri kümelerinde emir aramayı belirgin biçimde hızlandırır. `PriorityQueue`, en iyi alış ve satış emrine tüm listeyi taramadan erişmeyi sağlar. `TreeMap`, fiyat seviyelerini rapor anında yeniden sıralamak yerine sürekli sıralı tutar. `LinkedList`, işlem geçmişinin kronolojik yapısına uygundur. Ham ekleme testinde `ArrayList` daha hızlı görünebilir; çünkü yalnızca elemanı sona ekler. Buna karşılık iyileştirilmiş emir defteri, ekleme sırasında sonraki arama, iptal, öncelik ve raporlama işlemleri için gerekli yapıları da günceller.

## 8. Genel Değerlendirme

Seçilen veri yapıları borsa emir defteri problemi için uygundur ve BMT210 Veri Yapıları dersi beklentilerini karşılar. Proje; `PriorityQueue`, `HashMap`, `LinkedList`, `Stack`, `ArrayList`, `Set`, `TreeMap` ve graf benzeri ilişki yapısını anlamlı görevlerle kullanmaktadır.
