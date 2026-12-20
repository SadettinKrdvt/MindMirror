# Kullanıcı senaryoları

Deniz’in 21 günlük demo profilini aç. Aşağıdaki akışları kişisel kayıt girmeden deneyebilirsin. Her senaryoya başlangıç verileriyle dönmek için demodan çıkıp yeniden aç.

## 1. Enerjim değişince öneri değişiyor mu?

| Adım | Ekran | Beklenen davranış |
| --- | --- | --- |
| 1 | Ayna → Bugünü düzenle | Enerjiyi 5 yapıp kaydet. Avatarın hareketi hızlanır. |
| 2 | İkizim → Enerjim | Yanıtta 15 dakikalık bir başlangıç önerilir. Dayanak satırı enerji puanını gösterir. |
| 3 | Ayna → Bugünü düzenle | Enerjiyi 1 yapıp kaydet. Önceki sohbet temizlenir. |
| 4 | İkizim → Enerjim | Önerilen başlangıç süresi iki dakikaya düşer. |

## 2. Projeye mi başlasam, mola mı versem?

Ayna → Karar laboratuvarı yolunu izle. Deniz’in düzen tercihi 5, keşif tercihi 2 olmalı. Aşağıdaki değerlerle enerjiyi 5 seçip iki yolu karşılaştır.

| Seçenek | Keyif | Katkı | Çaba | Enerji 5 | Enerji 1 |
| --- | ---: | ---: | ---: | ---: | ---: |
| Proje | 4 | 5 | 5 | 82 | 67 |
| Mola | 5 | 2 | 1 | 68 | 75 |

Enerji düştüğünde düşük çabanın ağırlığı artar. Katkı ve keyif puanları aynı kalırken öneri sırası değişir. [Hesap yöntemine bak](MODELLER.md).

## 3. Geçmişteki bir notu nasıl bulurum?

Günlük ekranında “Kütüphane” sözcüğünü ara. Notlardan birini düzenleyip benzersiz bir kelime ekle. Kaydettikten sonra İkizim ekranında aynı kelimeyi sor. Dayanak satırındaki tarihi günlükle karşılaştır.

## 4. Eksik günler ortalamayı etkiliyor mu?

Analiz → 30 gün seçeneğini aç. Demo profilinde 21 gün kayıtlıdır. Kayıtsız dokuz günün grafikte boş kaldığını göster. Ardından Odak simülatörü ekranında ilk beş kaydın neden değerlendirme dışında tutulduğunu [test raporundan](TESTLER.md) incele.

## 5. Bir mektup ne zaman açılır?

Ayna → Mektuplar ekranında mevcut açık örneği oku. Yeni bir metin yaz, yedi gün seç ve mühürle. Kartta açılış tarihi görünür. Demo oturumu bittiğinde bu mektup kaybolur. Kalıcı bir deneme için kişisel profilde örnek metin kullan.
